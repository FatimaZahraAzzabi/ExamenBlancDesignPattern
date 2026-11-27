package net.fz.aspects;

import java.util.Arrays;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import net.fz.security.Secured;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;

@Aspect
public class LoggingAspect {

    private static final Logger LOG = Logger.getLogger("neural.trace");

    @Pointcut("execution(* ma.enset.neural..*.*(..))"
            + " && !within(ma.enset.neural.aspects..*)"
            + " && !within(java.util.logging.Handler+)"    // sinon la trace se trace elle-même
            + " && !within(java.util.logging.Formatter+)")
    void applicationMethods() { }

    @Around("applicationMethods()")
    public Object log(ProceedingJoinPoint jp) throws Throwable {
        // Les opérations métier sécurisées en INFO, tout le reste en FINE.
        boolean business = ((MethodSignature) jp.getSignature())
                .getMethod().isAnnotationPresent(Secured.class);
        Level level = business ? Level.INFO : Level.FINE;
        if (!LOG.isLoggable(level)) {
            return jp.proceed();
        }
        String method = jp.getSignature().getDeclaringType().getSimpleName()
                + "." + jp.getSignature().getName();
        boolean sensitive = jp.getSignature().getDeclaringTypeName()
                .startsWith("ma.enset.neural.security.");
        String args = sensitive ? "***" : Arrays.stream(jp.getArgs())
                .map(LoggingAspect::format).collect(Collectors.joining(", "));
        LOG.log(level, () -> "--> " + method + "(" + args + ")");
        long start = System.nanoTime();
        try {
            Object result = jp.proceed();
            long micros = (System.nanoTime() - start) / 1_000;
            LOG.log(level, () -> "<-- " + method + " [" + micros + " µs]");
            return result;
        } catch (Throwable t) {
            LOG.log(level, () -> "<!! " + method + " : " + t.getClass().getSimpleName()
                    + " - " + t.getMessage());
            throw t;
        }
    }

    /** N'appelle aucune méthode de l'application, pour éviter toute récursion. */
    private static String format(Object o) {
        if (o instanceof double[] vector) {
            return Arrays.toString(vector);
        }
        if (o == null || o instanceof Number || o instanceof String || o instanceof Boolean) {
            return String.valueOf(o);
        }
        return "<" + o.getClass().getSimpleName() + ">";
    }
}
