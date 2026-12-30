import React, { useEffect, useRef, useState } from "react";
import { Search, X } from "lucide-react";
import { Input } from "@/components/ui/input";
import { Button } from "@/components/ui/button";
import { searchComplaints } from "@/services/searchService";

export default function SearchComplaints({ onResults, onLoading }) {
  const [query, setQuery] = useState("");
  const size = 10;

  const onResultsRef = useRef(onResults);
  const onLoadingRef = useRef(onLoading);
  const hasSearchedRef = useRef(false);

  useEffect(() => {
    onResultsRef.current = onResults;
    onLoadingRef.current = onLoading;
  }, [onResults, onLoading]);

  const runSearch = async (searchText, currentPage = 0) => {
    try {
      onLoadingRef.current?.(true);
      hasSearchedRef.current = true;

      const data = await searchComplaints({
        q: searchText.trim(),
        page: currentPage,
        size,
      });

      onResultsRef.current?.(data);
    } catch (error) {
      console.error("Search error:", error);
      onResultsRef.current?.({
        content: [],
        totalElements: 0,
        totalPages: 0,
        number: 0,
      });
    } finally {
      onLoadingRef.current?.(false);
    }
  };

  useEffect(() => {
    const trimmed = query.trim();
    const timer = setTimeout(() => {
      if (trimmed) {
        runSearch(trimmed, 0);
      } else if (hasSearchedRef.current) {
        hasSearchedRef.current = false;
        onResultsRef.current?.(null);
      }
    }, 400);

    return () => clearTimeout(timer);
  }, [query]);

  const handleSearch = () => {
    if (!query.trim()) return;
    runSearch(query, 0);
  };

  const handleClear = () => {
    setQuery("");
    if (hasSearchedRef.current) {
      hasSearchedRef.current = false;
      onResultsRef.current?.(null);
    }
  };

  const handleKeyDown = (e) => {
    if (e.key === "Enter") {
      e.preventDefault();
      handleSearch();
    }
  };

  return (
    <div className="rounded-md border border-border bg-surface-subtle/50 p-3">
      <div className="flex flex-col gap-2 sm:flex-row sm:items-center">
        <div className="relative flex-1">
          <Search
            className="pointer-events-none absolute left-3 top-3 h-4 w-4 text-muted-foreground"
            aria-hidden="true"
          />
          <Input
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            onKeyDown={handleKeyDown}
            aria-label="Search complaints"
            placeholder="Search by complaint ID, title, description, category, or status..."
            className="pl-9"
          />
        </div>

        <div className="flex gap-2">
          <Button type="button" onClick={handleSearch}>
            <Search className="h-4 w-4" aria-hidden="true" />
            <span>Search</span>
          </Button>

          <Button type="button" variant="outline" onClick={handleClear}>
            <X className="h-4 w-4" aria-hidden="true" />
            <span>Clear</span>
          </Button>
        </div>
      </div>
    </div>
  );
}
