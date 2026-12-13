package com.carpool.carpool.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import com.carpool.carpool.entity.Ride;

final class RideFormats {

    static final DateTimeFormatter DATE_TIME =
            DateTimeFormatter.ofPattern("EEE, d MMM yyyy, h:mm a", Locale.ENGLISH);

    private RideFormats() {
    }

    static String route(Ride ride) {
        return ride.getSource() + " \u2192 " + ride.getDestination();
    }

    static String departure(Ride ride) {
        return LocalDateTime.of(ride.getDepartureDate(), ride.getDepartureTime()).format(DATE_TIME);
    }

    static boolean hasDeparted(Ride ride) {
        return !LocalDateTime.of(ride.getDepartureDate(), ride.getDepartureTime()).isAfter(LocalDateTime.now());
    }
}