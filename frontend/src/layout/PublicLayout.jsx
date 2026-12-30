import React from "react";
import { Outlet } from "react-router-dom";
import Footer from "@/components/Footer";
import PortalHeader from "@/components/PortalHeader";

const PublicLayout = () => {
  return (
    <div className="flex min-h-screen flex-col bg-background text-foreground">
      <PortalHeader />

      <main id="main-content" tabIndex={-1} className="flex-1 focus:outline-none">
        <Outlet />
      </main>

      <Footer />
    </div>
  );
};

export default PublicLayout;
