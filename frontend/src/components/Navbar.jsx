// import { motion } from "framer-motion";
// import { Bell, LogIn, User } from "lucide-react";
// import React from "react";
// import { Button } from "./ui/Button";
// import { Link } from "react-router-dom";
// import useAuthStore from "@/store/useAuthStore";
// import LogoBar from "./LogoBar";

// const Navbar = () => {
//   const { isAuthenticated, user } = useAuthStore();

//   const role = user?.role;

//   const getDashboardPath = () => {
//     if (role === "CITIZEN") return "/citizen/dashboard";
//     if (role === "OFFICER") return "/officer/dashboard";
//     if (role === "DEPARTMENT_ADMIN") return "/admin/dashboard";
//     if (role === "SUPER_ADMIN") return "/super-admin";
//     return "/";
//   };

//   return (
//     <header className="sticky top-0 z-50 border-b border-slate-200 bg-white/80 backdrop-blur-md">
//       <div className="container mx-auto px-4 sm:px-6 lg:px-8">
//         <div className="flex h-16 items-center justify-between">

//           {/* LEFT: LOGO */}
//           <Link to="/" className="flex items-center gap-2">
//             <LogoBar role={role} />
//           </Link>

//           {/* CENTER NAV */}
//           <motion.nav
//             initial={{ opacity: 0, y: -10 }}
//             animate={{ opacity: 1, y: 0 }}
//             className="hidden md:flex items-center gap-6 text-sm font-medium text-slate-600"
//           >
//             <Link to="/" className="hover:text-primary transition">
//               Home
//             </Link>
//             <Link to="/about" className="hover:text-primary transition">
//               About
//             </Link>
//             <Link to="/services" className="hover:text-primary transition">
//               Services
//             </Link>
//           </motion.nav>

//           {/* RIGHT SIDE */}
//           <div className="flex items-center gap-3">
//             {isAuthenticated && (
//               <Button
//                 variant="outline"
//                 size="icon"
//                 className="rounded-full border-slate-300"
//               >
//                 <Bell className="h-4 w-4" />
//               </Button>
//             )}

//             {!isAuthenticated ? (
//               <Button className="rounded-full px-5" asChild>
//                 <Link to="/login">
//                   <LogIn className="mr-2 h-4 w-4" />
//                   Login
//                 </Link>
//               </Button>
//             ) : (
//               <Link to="/citizen/me">
//                 <div className="flex items-center gap-3 rounded-full border border-slate-200 bg-white px-4 py-2 shadow-sm hover:shadow-md transition">

//                   {/* Avatar */}
//                   <div className="flex h-9 w-9 items-center justify-center rounded-full bg-slate-100">
//                     <User className="h-4 w-4 text-slate-600" />
//                   </div>

//                   {/* User Info */}
//                   <div className="hidden sm:block text-left">
//                     <p className="text-sm font-medium text-slate-800">
//                       {user?.firstName || "User"}
//                     </p>
//                     <p className="text-xs text-slate-500">
//                       {role?.replace("_", " ")}
//                     </p>
//                   </div>
//                 </div>
//               </Link>
//             )}
//           </div>
//         </div>
//       </div>
//     </header>
//   );
// };

// export default Navbar;