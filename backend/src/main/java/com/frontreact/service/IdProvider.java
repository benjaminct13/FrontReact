package com.frontreact.service;

public interface IdProvider {
    long nextSequence(String sequenceName);
}
