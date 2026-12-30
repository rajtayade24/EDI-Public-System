import React from "react";
import { MapPin, X } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";

const AddressCard = ({
  address,
  index,
  onChange,
  onRemove,
  canRemove,
  readOnly = false,
}) => {
  const prefix = `address-${index}`;

  return (
    <div className="rounded-md border border-border bg-surface-subtle/50 p-4">
      <div className="mb-3 flex items-center justify-between gap-3 border-b border-border pb-2.5">
        <div className="flex items-center gap-2">
          <MapPin className="h-4 w-4 text-primary" aria-hidden="true" />
          <h4 className="text-sm font-semibold text-foreground">
            Address {index + 1}
          </h4>
        </div>

        {canRemove && (
          <Button
            type="button"
            variant="ghost"
            size="sm"
            onClick={onRemove}
            className="h-8 text-destructive hover:text-destructive"
          >
            <X className="h-4 w-4" aria-hidden="true" />
            <span>Remove</span>
          </Button>
        )}
      </div>

      <div className="grid gap-3 md:grid-cols-2">
        <div className="space-y-1.5 md:col-span-2">
          <Label htmlFor={`${prefix}-line1`}>Address Line 1</Label>
          <Input
            id={`${prefix}-line1`}
            value={address.line1 || ""}
            onChange={(e) => onChange(index, "line1", e.target.value)}
            placeholder="Flat / House No / Street"
            readOnly={readOnly}
            className={readOnly ? "bg-muted/60" : undefined}
          />
        </div>

        <div className="space-y-1.5 md:col-span-2">
          <Label htmlFor={`${prefix}-line2`}>Address Line 2</Label>
          <Input
            id={`${prefix}-line2`}
            value={address.line2 || ""}
            onChange={(e) => onChange(index, "line2", e.target.value)}
            placeholder="Area / Landmark"
            readOnly={readOnly}
            className={readOnly ? "bg-muted/60" : undefined}
          />
        </div>

        <div className="space-y-1.5">
          <Label htmlFor={`${prefix}-city`}>City</Label>
          <Input
            id={`${prefix}-city`}
            value={address.city || ""}
            onChange={(e) => onChange(index, "city", e.target.value)}
            placeholder="City or town"
            readOnly={readOnly}
            className={readOnly ? "bg-muted/60" : undefined}
          />
        </div>

        <div className="space-y-1.5">
          <Label htmlFor={`${prefix}-state`}>State</Label>
          <Input
            id={`${prefix}-state`}
            value={address.state || ""}
            onChange={(e) => onChange(index, "state", e.target.value)}
            placeholder="State"
            readOnly={readOnly}
            className={readOnly ? "bg-muted/60" : undefined}
          />
        </div>

        <div className="space-y-1.5">
          <Label htmlFor={`${prefix}-pincode`}>Pincode</Label>
          <Input
            id={`${prefix}-pincode`}
            value={address.pincode || ""}
            onChange={(e) => onChange(index, "pincode", e.target.value)}
            placeholder="6-digit pincode"
            readOnly={readOnly}
            className={readOnly ? "bg-muted/60" : undefined}
          />
        </div>

        <div className="space-y-1.5">
          <Label htmlFor={`${prefix}-country`}>Country</Label>
          <Input
            id={`${prefix}-country`}
            value={address.country || ""}
            onChange={(e) => onChange(index, "country", e.target.value)}
            placeholder="India"
            readOnly={readOnly}
            className={readOnly ? "bg-muted/60" : undefined}
          />
        </div>
      </div>
    </div>
  );
};

export default AddressCard;
