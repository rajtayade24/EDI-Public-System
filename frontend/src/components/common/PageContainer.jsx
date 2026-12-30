import React from "react";
import { cn } from "@/lib/utils";

export default function PageContainer({
  children,
  className,
  as = "div",
  ...props
}) {
  const ContainerTag = as;

  return (
    <ContainerTag
      className={cn(
        "mx-auto w-full max-w-7xl min-w-0 px-4 py-6 sm:px-6 lg:px-8",
        className
      )}
      {...props}
    >
      {children}
    </ContainerTag>
  );
}
