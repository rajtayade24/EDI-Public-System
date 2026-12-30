import React from "react";

export default function SectionTitle({ icon, title, description }) {
  const IconComponent = icon;

  return (
    <div className="flex items-start gap-3">
      {IconComponent ? (
        <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-md border border-primary/20 bg-primary/10 text-primary">
          <IconComponent className="h-5 w-5" aria-hidden="true" />
        </div>
      ) : null}
      <div>
        <h3 className="text-base font-semibold text-foreground">{title}</h3>
        <p className="text-sm text-muted-foreground">{description}</p>
      </div>
    </div>
  );
}
