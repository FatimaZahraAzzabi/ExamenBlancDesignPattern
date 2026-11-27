package net.fz.aspects;

import java.util.Arrays;
import net.fz.security.Secured;
import net.fz.security.SecurityContext;
import net.fz.security.User;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;

/** Contrôle d'accès : authentification puis autorisation par rôle. */
@Aspect
public class SecurityAspect {

    @Before("execution(* *(..)) && @annotation(secured)")
    public void check(Secured secured) {
        User user = SecurityContext.currentUser();
        if (user == null) {
            throw new SecurityException("Accès refusé : aucun utilisateur authentifié");
        }
        if (Arrays.stream(secured.value()).noneMatch(user.roles()::contains)) {
            throw new SecurityException("Accès refusé à " + user.name()
                    + " : rôle requis " + Arrays.toString(secured.value()));
        }
    }
}
