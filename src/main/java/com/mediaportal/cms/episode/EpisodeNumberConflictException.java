package com.mediaportal.cms.episode;

public class EpisodeNumberConflictException extends RuntimeException {
    public EpisodeNumberConflictException(int number, Throwable cause) {
        super("Номер эпизода " + number + " уже занят в этом подкасте", cause);
    }
}
