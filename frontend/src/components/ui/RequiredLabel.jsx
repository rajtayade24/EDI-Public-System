import { Label } from "@/components/ui/label";
import { cn } from "@/lib/utils";

export default function RequiredLabel({
  htmlFor,
  children,
  required = false,
  className = "",
}) {
  return (
    <Label htmlFor={htmlFor} className={cn("text-foreground", className)}>
      {children}
      {required && (
        <>
          <span className="ml-1 text-destructive" aria-hidden="true">
            *
          </span>
          <span className="sr-only"> (required)</span>
        </>
      )}
    </Label>
  );
}
