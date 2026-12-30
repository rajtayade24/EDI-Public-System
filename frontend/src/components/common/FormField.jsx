import React from "react";
import RequiredLabel from "@/components/ui/RequiredLabel";
import { cn } from "@/lib/utils";

export default function FormField({
  id,
  label,
  required = false,
  hint,
  error,
  children,
  className,
}) {
  return (
    <div className={cn("space-y-1.5", className)}>
      {label ? (
        <RequiredLabel htmlFor={id} required={required}>
          {label}
        </RequiredLabel>
      ) : null}

      {children}

      {hint && !error ? (
        <p className="text-xs leading-5 text-muted-foreground">{hint}</p>
      ) : null}

      {error ? (
        <p role="alert" className="text-xs font-medium leading-5 text-destructive">
          {error}
        </p>
      ) : null}
    </div>
  );
}
