package com.airtribe.libraryManagement.util;

import java.util.logging.Logger;

public class NotificationService {
    private static final Logger logger = Logger.getLogger(NotificationService.class.getName());

    public void notifyPatronReservationAvailable(String patronId, String isbn) {
        // In a real system: send email/SMS. Here we log.
        logger.info(String.format("Notify patron %s: reserved book %s is available", patronId, isbn));
    }
}
