package com.mediaportal.cms.exceptions;

public class CommentDeletedException extends RuntimeException {

    public CommentDeletedException(String message) {
        super(message);
    }
}