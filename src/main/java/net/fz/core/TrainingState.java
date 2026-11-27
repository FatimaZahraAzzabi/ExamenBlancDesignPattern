package net.fz.core;

class TrainingState extends NetworkState {
    @Override NetworkStatus status() { return NetworkStatus.TRAINING; }
}
