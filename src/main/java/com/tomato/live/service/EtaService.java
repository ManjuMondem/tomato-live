package com.tomato.live.service;

import org.springframework.stereotype.Service;

@Service
public class EtaService {

    private static final double EARTH_RADIUS = 6371.0;
    private static final double AVERAGE_SPEED = 25.0;

    public double calculateDistance(
            double lat1, double lon1,
            double lat2, double lon2) {

        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double a = Math.sin(dLat / 2)
                * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1))
                * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2)
                * Math.sin(dLon / 2);

        a = Math.max(0, Math.min(1, a));

        double c = 2 * Math.atan2(
                Math.sqrt(a),
                Math.sqrt(1 - a)
        );

        return EARTH_RADIUS * c;
    }

    public int calculateEta(double distanceKm) {

        return Math.max(1, (int) Math.ceil(
                (distanceKm / AVERAGE_SPEED) * 60
        ));
    }
}