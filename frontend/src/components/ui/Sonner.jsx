import React from "react";
import { Toaster as Sonner, toast } from "sonner";

function Toaster(props) {
  return (
    <Sonner
      richColors
      position="top-right"
      closeButton
      duration={4000}
      className="toaster group top-20"
      toastOptions={{
        classNames: {
          toast:
            "group toast rounded-md border border-border bg-card text-foreground shadow-md",
          description: "text-sm text-muted-foreground",
          actionButton:
            "rounded-sm bg-primary text-primary-foreground",
          cancelButton:
            "rounded-sm bg-muted text-muted-foreground",
        },
      }}
      {...props}
    />
  );
}

export { Toaster, toast };
