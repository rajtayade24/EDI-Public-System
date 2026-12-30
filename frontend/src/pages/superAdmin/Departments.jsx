import React, { useCallback, useEffect, useMemo, useState } from "react";
import {
  AlertCircle,
  Building2,
  Calendar,
  Eye,
  RefreshCcw,
  Search,
} from "lucide-react";
import { Button } from "@/components/ui/button";
import { Badge } from "@/components/ui/badge";
import { Input } from "@/components/ui/input";
import { Skeleton } from "@/components/ui/skeleton";
import { Alert, AlertDescription, AlertTitle } from "@/components/ui/alert";
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogHeader,
  DialogTitle,
} from "@/components/ui/dialog";
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "@/components/ui/table";
import StatCard from "@/components/StatCard";
import { EmptyState, PageHeading, SectionPanel } from "@/components/common";
import { getAllDepartments, getDepartmentById } from "@/services/departmentService";
import { formatDate } from "@/utils/formatDate";

function LoadingState() {
  return (
    <div className="space-y-3">
      {Array.from({ length: 5 }).map((_, i) => (
        <Skeleton key={i} className="h-16 w-full rounded-md" />
      ))}
    </div>
  );
}

export default function Departments() {
  const [departments, setDepartments] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [search, setSearch] = useState("");

  const [selectedDept, setSelectedDept] = useState(null);
  const [detailLoading, setDetailLoading] = useState(false);

  const fetchDepartments = useCallback(async () => {
    try {
      setLoading(true);
      setError("");
      const data = await getAllDepartments();
      setDepartments(Array.isArray(data) ? data : []);
    } catch (err) {
      setError(err?.message || "Failed to load departments");
      setDepartments([]);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    fetchDepartments();
  }, [fetchDepartments]);

  const handleInspect = async (dept) => {
    setSelectedDept(dept);
    if (!dept?.id) return;
    try {
      setDetailLoading(true);
      const fresh = await getDepartmentById(dept.id);
      if (fresh) setSelectedDept(fresh);
    } catch {
      // Keep the already loaded row data if the detail fetch fails
    } finally {
      setDetailLoading(false);
    }
  };

  const filteredDepartments = useMemo(() => {
    const q = search.trim().toLowerCase();
    if (!q) return departments;

    return departments.filter((dept) => {
      const name = (dept.name || "").toLowerCase();
      const desc = (dept.description || "").toLowerCase();
      return name.includes(q) || desc.includes(q);
    });
  }, [departments, search]);

  return (
    <div className="space-y-6">
      <PageHeading
        sectionLabel="Super Admin"
        title="Departments"
        description="Inspect registered municipal/service departments available for complaint routing."
        actions={
          <Button
            type="button"
            variant="outline"
            size="sm"
            onClick={fetchDepartments}
            disabled={loading}
          >
            <RefreshCcw
              className={`h-4 w-4 ${loading ? "animate-spin" : ""}`}
              aria-hidden="true"
            />
            <span>Refresh</span>
          </Button>
        }
      />

      <div className="grid gap-4 sm:grid-cols-2">
        <StatCard
          icon={Building2}
          title="Registered Departments"
          value={departments.length}
          description="Total departments returned by the system"
        />
        <StatCard
          icon={Search}
          title="Filtered Results"
          value={filteredDepartments.length}
          description="Departments matching your search query"
        />
      </div>

      <SectionPanel
        title="Search Departments"
        description="Filter the department directory by name or description."
      >
        <div className="max-w-lg space-y-1.5">
          <label
            htmlFor="sa-dept-search"
            className="block text-sm font-medium text-foreground"
          >
            Department Search
          </label>
          <div className="relative">
            <Search
              className="pointer-events-none absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground"
              aria-hidden="true"
            />
            <Input
              id="sa-dept-search"
              value={search}
              onChange={(e) => setSearch(e.target.value)}
              placeholder="Search department name or description..."
              className="pl-9"
            />
          </div>
        </div>
      </SectionPanel>

      <SectionPanel
        title="Department Directory"
        description="Read-only department registry configured for complaint triage and officer assignment."
      >
        {loading ? (
          <LoadingState />
        ) : error ? (
          <Alert variant="destructive">
            <AlertCircle className="h-4 w-4" aria-hidden="true" />
            <AlertTitle>Unable to load departments</AlertTitle>
            <AlertDescription className="mt-1 flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
              <span>{error}</span>
              <Button
                type="button"
                variant="outline"
                size="sm"
                onClick={fetchDepartments}
              >
                Retry
              </Button>
            </AlertDescription>
          </Alert>
        ) : filteredDepartments.length === 0 ? (
          <EmptyState
            title="No departments found"
            description="Try clearing the search query or refreshing the list."
            action={
              search ? (
                <Button
                  type="button"
                  variant="outline"
                  size="sm"
                  onClick={() => setSearch("")}
                >
                  Clear Search
                </Button>
              ) : null
            }
          />
        ) : (
          <>
            <div className="hidden overflow-x-auto md:block">
              <Table>
                <TableHeader>
                  <TableRow>
                    <TableHead>ID</TableHead>
                    <TableHead>Department Name</TableHead>
                    <TableHead>Description</TableHead>
                    <TableHead>Created</TableHead>
                    <TableHead>Updated</TableHead>
                    <TableHead className="text-right">Details</TableHead>
                  </TableRow>
                </TableHeader>
                <TableBody>
                  {filteredDepartments.map((dept) => (
                    <TableRow key={dept.id}>
                      <TableCell className="font-mono text-xs text-muted-foreground">
                        #{dept.id}
                      </TableCell>
                      <TableCell className="font-medium text-foreground">
                        {dept.name}
                      </TableCell>
                      <TableCell className="max-w-md text-sm text-muted-foreground">
                        {dept.description || "No description available"}
                      </TableCell>
                      <TableCell className="whitespace-nowrap text-xs text-muted-foreground">
                        {formatDate(dept.createdAt)}
                      </TableCell>
                      <TableCell className="whitespace-nowrap text-xs text-muted-foreground">
                        {formatDate(dept.updatedAt)}
                      </TableCell>
                      <TableCell className="text-right">
                        <Button
                          type="button"
                          variant="outline"
                          size="sm"
                          onClick={() => handleInspect(dept)}
                        >
                          <Eye className="h-3.5 w-3.5" aria-hidden="true" />
                          <span>View</span>
                        </Button>
                      </TableCell>
                    </TableRow>
                  ))}
                </TableBody>
              </Table>
            </div>

            <div className="grid gap-3 md:hidden">
              {filteredDepartments.map((dept) => (
                <div
                  key={dept.id}
                  className="rounded-md border border-border bg-background p-4"
                >
                  <div className="flex items-start justify-between gap-2">
                    <h3 className="font-semibold text-foreground">{dept.name}</h3>
                    <Badge variant="neutral">ID: {dept.id}</Badge>
                  </div>
                  <p className="mt-1.5 text-sm text-muted-foreground">
                    {dept.description || "No description available"}
                  </p>
                  <div className="mt-3 flex flex-wrap gap-3 border-t border-border pt-2.5 text-xs text-muted-foreground">
                    <span className="inline-flex items-center gap-1">
                      <Calendar className="h-3.5 w-3.5" aria-hidden="true" />
                      Created: {formatDate(dept.createdAt)}
                    </span>
                    <span>Updated: {formatDate(dept.updatedAt)}</span>
                  </div>
                  <div className="mt-3">
                    <Button
                      type="button"
                      variant="outline"
                      size="sm"
                      className="w-full"
                      onClick={() => handleInspect(dept)}
                    >
                      View Department Details
                    </Button>
                  </div>
                </div>
              ))}
            </div>
          </>
        )}
      </SectionPanel>

      <Dialog
        open={Boolean(selectedDept)}
        onOpenChange={(open) => !open && setSelectedDept(null)}
      >
        <DialogContent>
          <DialogHeader>
            <DialogTitle>{selectedDept?.name || "Department Details"}</DialogTitle>
            <DialogDescription>
              {detailLoading
                ? "Refreshing department record..."
                : "Department metadata from the portal registry."}
            </DialogDescription>
          </DialogHeader>

          {selectedDept ? (
            <dl className="grid gap-3 text-sm sm:grid-cols-2">
              <div>
                <dt className="text-xs font-medium text-muted-foreground">
                  Department ID
                </dt>
                <dd className="mt-0.5 text-foreground">{selectedDept.id ?? "—"}</dd>
              </div>
              <div>
                <dt className="text-xs font-medium text-muted-foreground">Name</dt>
                <dd className="mt-0.5 text-foreground">{selectedDept.name || "—"}</dd>
              </div>
              <div className="sm:col-span-2">
                <dt className="text-xs font-medium text-muted-foreground">
                  Description
                </dt>
                <dd className="mt-0.5 text-foreground">
                  {selectedDept.description || "No description provided."}
                </dd>
              </div>
              <div>
                <dt className="text-xs font-medium text-muted-foreground">Created</dt>
                <dd className="mt-0.5 text-foreground">
                  {formatDate(selectedDept.createdAt)}
                </dd>
              </div>
              <div>
                <dt className="text-xs font-medium text-muted-foreground">Updated</dt>
                <dd className="mt-0.5 text-foreground">
                  {formatDate(selectedDept.updatedAt)}
                </dd>
              </div>
            </dl>
          ) : null}
        </DialogContent>
      </Dialog>
    </div>
  );
}
