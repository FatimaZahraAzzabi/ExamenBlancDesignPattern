package net.fz.observer;

import net.fz.core.NetworkStatus;

public record StateChangeEvent(NetworkStatus previous, NetworkStatus current,
                               int epochs, double error) { }
