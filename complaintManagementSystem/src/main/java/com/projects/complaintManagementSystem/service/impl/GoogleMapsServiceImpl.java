package com.projects.complaintManagementSystem.service.impl;

import com.google.maps.DistanceMatrixApi;
import com.google.maps.GeoApiContext;
import com.google.maps.GeocodingApi;
import com.google.maps.model.DistanceMatrix;
import com.google.maps.model.GeocodingResult;
import com.google.maps.model.LatLng;
import com.google.maps.model.TravelMode;
import com.projects.complaintManagementSystem.dto.response.googleMap.DistanceResponseDto;
import com.projects.complaintManagementSystem.dto.response.googleMap.GeoLocationResponseDto;
import com.projects.complaintManagementSystem.service.GoogleMapsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GoogleMapsServiceImpl implements GoogleMapsService {

    private final GeoApiContext geoApiContext;

    @Override
    public GeoLocationResponseDto geocodeAddress(String address) {
        try {
            GeocodingResult[] results = GeocodingApi.geocode(geoApiContext, address).await();

            if (results == null || results.length == 0) {
                throw new RuntimeException("No location found for address");
            }

            GeocodingResult result = results[0];

            return GeoLocationResponseDto.builder()
                    .formattedAddress(result.formattedAddress)
                    .latitude(result.geometry.location.lat)
                    .longitude(result.geometry.location.lng)
                    .build();

        } catch (Exception e) {
            throw new RuntimeException("Geocoding failed", e);
        }
    }

    @Override
    public GeoLocationResponseDto reverseGeocode(Double latitude, Double longitude) {
        try {
            GeocodingResult[] results = GeocodingApi.reverseGeocode(
                    geoApiContext,
                    new LatLng(latitude, longitude)
            ).await();

            if (results == null || results.length == 0) {
                throw new RuntimeException("No address found for coordinates");
            }

            GeocodingResult result = results[0];

            return GeoLocationResponseDto.builder()
                    .formattedAddress(result.formattedAddress)
                    .latitude(result.geometry.location.lat)
                    .longitude(result.geometry.location.lng)
                    .build();

        } catch (Exception e) {
            throw new RuntimeException("Reverse geocoding failed", e);
        }
    }

    @Override
    public DistanceResponseDto getDistance(String origin, String destination) {
        try {
            DistanceMatrix matrix = DistanceMatrixApi.getDistanceMatrix(
                    geoApiContext,
                    new String[]{origin},
                    new String[]{destination}
            ).mode(TravelMode.DRIVING).await();

            if (matrix.rows == null || matrix.rows.length == 0
                    || matrix.rows[0].elements == null || matrix.rows[0].elements.length == 0) {
                throw new RuntimeException("Distance not found");
            }

            var element = matrix.rows[0].elements[0];

            return DistanceResponseDto.builder()
                    .origin(origin)
                    .destination(destination)
                    .distanceText(element.distance != null ? element.distance.humanReadable : null)
                    .distanceMeters(element.distance != null ? element.distance.inMeters : null)
                    .durationText(element.duration != null ? element.duration.humanReadable : null)
                    .durationSeconds(element.duration != null ? element.duration.inSeconds : null)
                    .build();

        } catch (Exception e) {
            throw new RuntimeException("Distance calculation failed", e);
        }
    }


//    @Override
//    public List<String> autocompleteAddress(String input) {
//        try {
//            AutocompletePrediction[] predictions =
//                    PlacesApi.placeAutocomplete(geoApiContext, input).await();
//
//            if (predictions == null || predictions.length == 0) {
//                return List.of();
//            }
//
//            return java.util.Arrays.stream(predictions)
//                    .map(prediction -> prediction.description)
//                    .toList();
//
//        } catch (Exception e) {
//            throw new RuntimeException("Address autocomplete failed", e);
//        }
//    }

//    @Override
//    public String getRouteSummary(String origin, String destination) {
//        try {
//            DirectionsRoute[] routes = DirectionsApi.getDirections(
//                    geoApiContext,
//                    origin,
//                    destination
//            ).mode(TravelMode.DRIVING).await();
//
//            if (routes == null || routes.length == 0) {
//                throw new RuntimeException("Route not found");
//            }
//
//            var leg = routes[0].legs[0];
//
//            return "Distance: " + leg.distance.humanReadable +
//                    ", Duration: " + leg.duration.humanReadable;
//
//        } catch (Exception e) {
//            throw new RuntimeException("Route calculation failed", e);
//        }
//    }

//    @Override
//    public Double calculateDistanceKm(String origin, String destination) {
//        try {
//            DistanceMatrix matrix = DistanceMatrixApi.getDistanceMatrix(
//                    geoApiContext,
//                    new String[]{origin},
//                    new String[]{destination}
//            ).mode(TravelMode.DRIVING).await();
//
//            if (matrix.rows == null || matrix.rows.length == 0
//                    || matrix.rows[0].elements == null || matrix.rows[0].elements.length == 0
//                    || matrix.rows[0].elements[0].distance == null) {
//                throw new RuntimeException("Distance not found");
//            }
//
//            long meters = matrix.rows[0].elements[0].distance.inMeters;
//            return meters / 1000.0;
//
//        } catch (Exception e) {
//            throw new RuntimeException("Distance calculation failed", e);
//        }
//    }
//
//    public Department findNearestDepartment(List<Department> departments, String complaintAddress) {
//        Department nearest = null;
//        double minDistance = Double.MAX_VALUE;
//
//        for (Department dept : departments) {
//            Double km = calculateDistanceKm(complaintAddress, dept.getAddress());
//
//            if (km < minDistance) {
//                minDistance = km;
//                nearest = dept;
//            }
//        }
//
//        return nearest;
//    }
}