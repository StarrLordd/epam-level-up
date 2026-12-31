package com.example.rate_limiter.service;

import org.springframework.stereotype.Service;

import java.util.concurrent.Semaphore;

@Service
public class SemaphoreService {
    private final Semaphore semaphore = new Semaphore(3);

    public boolean processRequest() throws InterruptedException {
        if(!semaphore.tryAcquire()){return false;}

        try{
            Thread.sleep(1000);
            return true;
        }
        finally{
            semaphore.release();
        }
    }
}
