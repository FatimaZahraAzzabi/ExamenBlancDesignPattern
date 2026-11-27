package net.fz.aspects;

import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.DeclarePrecedence;

@Aspect
@DeclarePrecedence("ma.enset.neural.aspects.LoggingAspect, ma.enset.neural.aspects.SecurityAspect")
public class AspectOrder { }
