import React, { useEffect, useMemo, useState } from "react";
import {
  AdvancedMarker,
  APIProvider,
  Map,
  useMap,
} from "@vis.gl/react-google-maps";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { LocateFixed, MapPin, Search } from "lucide-react";
import { toast } from "sonner";

function RecenterMap({ position }) {
  const map = useMap();
  const lat = position?.lat;
  const lng = position?.lng;

  useEffect(() => {
    if (!map || typeof lat !== "number" || typeof lng !== "number") return;
    map.panTo({ lat, lng });
  }, [map, lat, lng]);

  return null;
}

export default function ComplaintMapPicker({
  apiKey,
  latitude,
  longitude,
  locationHint,
  onLocationChange,
}) {
  const [searchText, setSearchText] = useState(locationHint || "");
  const [loadingGeo, setLoadingGeo] = useState(false);
  const [loadingSearch, setLoadingSearch] = useState(false);

  const selectedPosition = useMemo(() => {
    const lat = Number(latitude);
    const lng = Number(longitude);

    if (!Number.isFinite(lat) || !Number.isFinite(lng) || (!latitude && !longitude)) {
      return { lat: 18.5204, lng: 73.8567 };
    }

    return { lat, lng };
  }, [latitude, longitude]);

  useEffect(() => {
    setSearchText(locationHint || "");
  }, [locationHint]);

  const updateLocation = (lat, lng, hint = "") => {
    onLocationChange({
      latitude: lat,
      longitude: lng,
      locationHint: hint,
    });
  };

  const reverseGeocode = async (lat, lng) => {
    try {
      const res = await fetch(
        `https://maps.googleapis.com/maps/api/geocode/json?latlng=${lat},${lng}&key=${apiKey}`
      );
      const data = await res.json();
      return data.results?.[0]?.formatted_address || "";
    } catch {
      return "";
    }
  };

  const handleMapClick = async (e) => {
    const lat = e?.detail?.latLng?.lat;
    const lng = e?.detail?.latLng?.lng;

    if (typeof lat !== "number" || typeof lng !== "number") return;

    const hint = await reverseGeocode(lat, lng);
    updateLocation(lat.toFixed(6), lng.toFixed(6), hint);
    setSearchText(hint);
  };

  const handleCurrentLocation = () => {
    setLoadingGeo(true);

    if (!navigator.geolocation) {
      toast.error("Geolocation is not supported in this browser.");
      setLoadingGeo(false);
      return;
    }

    navigator.geolocation.getCurrentPosition(
      async (position) => {
        const lat = position.coords.latitude.toFixed(6);
        const lng = position.coords.longitude.toFixed(6);

        const hint = await reverseGeocode(lat, lng);
        updateLocation(lat, lng, hint);
        setSearchText(hint);
        toast.success("Current location coordinates captured.");

        setLoadingGeo(false);
      },
      () => {
        toast.error("Location permission denied or unavailable.");
        setLoadingGeo(false);
      },
      {
        enableHighAccuracy: true,
        timeout: 30000,
        maximumAge: 0,
      }
    );
  };

  const handleSearchLocation = async () => {
    if (!searchText.trim()) return;

    setLoadingSearch(true);
    try {
      const res = await fetch(
        `https://maps.googleapis.com/maps/api/geocode/json?address=${encodeURIComponent(
          searchText
        )}&key=${apiKey}`
      );
      const data = await res.json();

      const result = data.results?.[0];
      const loc = result?.geometry?.location;

      if (loc) {
        updateLocation(
          loc.lat.toFixed(6),
          loc.lng.toFixed(6),
          result.formatted_address || searchText
        );
      } else {
        toast.error("Location could not be found. Try another search term.");
      }
    } catch {
      toast.error("Unable to search location.");
    } finally {
      setLoadingSearch(false);
    }
  };

  return (
    <APIProvider apiKey={apiKey}>
      <div className="space-y-3">
        <div className="flex flex-col gap-2 sm:flex-row">
          <div className="relative flex-1">
            <MapPin
              className="pointer-events-none absolute left-3 top-3 h-4 w-4 text-muted-foreground"
              aria-hidden="true"
            />
            <Input
              id="locationHint"
              value={searchText}
              onChange={(e) => setSearchText(e.target.value)}
              onKeyDown={(e) => {
                if (e.key === "Enter") {
                  e.preventDefault();
                  handleSearchLocation();
                }
              }}
              placeholder="Search area, street, or landmark..."
              className="pl-9"
            />
          </div>

          <Button
            type="button"
            onClick={handleSearchLocation}
            variant="outline"
            disabled={loadingSearch}
          >
            <Search className="h-4 w-4" aria-hidden="true" />
            <span>{loadingSearch ? "Searching..." : "Search Location"}</span>
          </Button>
        </div>

        <div className="overflow-hidden rounded-md border border-border bg-card">
          <div className="h-[360px] w-full">
            <Map
              mapId={import.meta.env.VITE_GOOGLE_MAP_ID}
              defaultCenter={selectedPosition}
              defaultZoom={11}
              gestureHandling="greedy"
              onClick={handleMapClick}
              disableDefaultUI={false}
            >
              <RecenterMap position={selectedPosition} />

              <AdvancedMarker
                position={selectedPosition}
                draggable
                onDragEnd={async (e) => {
                  const lat = e.latLng.lat();
                  const lng = e.latLng.lng();

                  const hint = await reverseGeocode(lat, lng);

                  updateLocation(lat.toFixed(6), lng.toFixed(6), hint);
                  setSearchText(hint);
                }}
              >
                <div className="flex h-8 w-8 items-center justify-center rounded-full border-2 border-white bg-primary text-primary-foreground shadow-md">
                  <MapPin className="h-4 w-4" aria-hidden="true" />
                </div>
              </AdvancedMarker>
            </Map>
          </div>
        </div>

        <div className="flex flex-wrap items-center gap-3">
          <Button
            type="button"
            variant="outline"
            size="sm"
            onClick={handleCurrentLocation}
            disabled={loadingGeo}
          >
            <LocateFixed className="h-4 w-4" aria-hidden="true" />
            <span>{loadingGeo ? "Fetching..." : "Use Current Location"}</span>
          </Button>

          <div className="rounded-md border border-border bg-card px-3 py-1.5 text-xs text-foreground">
            <span className="font-semibold">Latitude:</span>{" "}
            <span className="font-mono">{latitude || "Not set"}</span>
            <span className="mx-2 text-muted-foreground">|</span>
            <span className="font-semibold">Longitude:</span>{" "}
            <span className="font-mono">{longitude || "Not set"}</span>
          </div>
        </div>

        {locationHint ? (
          <div className="rounded-md border border-border bg-card px-3.5 py-2.5 text-xs text-muted-foreground">
            <span className="font-semibold text-foreground">Selected address:</span>{" "}
            {locationHint}
          </div>
        ) : null}
      </div>
    </APIProvider>
  );
}
