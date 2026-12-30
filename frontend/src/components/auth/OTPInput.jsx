import React from "react";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";

export default function OTPInput({
  value,
  onChange,
  label,
  placeholder,
  icon,
  maxLength = 6,
}) {
  const IconComponent = icon;
  const inputId = label ? label.toLowerCase().replace(/\s+/g, "-") : undefined;

  return (
    <div className="space-y-1.5">
      <Label htmlFor={inputId} className="text-sm font-medium text-foreground">
        {label}
      </Label>
      <div className="relative">
        {IconComponent ? (
          <IconComponent
            className="pointer-events-none absolute left-3 top-3 h-4 w-4 text-muted-foreground"
            aria-hidden="true"
          />
        ) : null}
        <Input
          id={inputId}
          value={value}
          onChange={onChange}
          inputMode="numeric"
          maxLength={maxLength}
          placeholder={placeholder}
          className={IconComponent ? "pl-9" : undefined}
        />
      </div>
    </div>
  );
}
