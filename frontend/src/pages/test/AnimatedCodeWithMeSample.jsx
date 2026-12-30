











// import React, { Suspense, useEffect, useMemo, useRef, useState } from "react";
// import { Canvas, useFrame } from "@react-three/fiber";
// import {
//   Float,
//   Line,
//   MeshDistortMaterial,
//   RoundedBox,
//   Sparkles,
//   Text,
//   Environment,
//   OrbitControls,
// } from "@react-three/drei";
// import {
//   motion,
//   useMotionValue,
//   useSpring,
//   useScroll,
//   useTransform,
// } from "framer-motion";
// import {
//   ArrowRight,
//   CircuitBoard,
//   Cpu,
//   Layers3,
//   Orbit,
//   Shield,
//   Sparkles as SparklesIcon,
//   TerminalSquare,
//   Waves,
// } from "lucide-react";
// import * as THREE from "three";

// const stats = [
//   ["Latency", "3.2ms"],
//   ["Nodes", "418"],
//   ["Render depth", "12 layers"],
//   ["Stability", "Mutable"],
// ];

// const capabilities = [
//   {
//     title: "Scene engine",
//     text: "A multi-layer stage with 3D motion, animated gradients, and scroll-linked perspective shifts.",
//     icon: Layers3,
//   },
//   {
//     title: "Spatial command bar",
//     text: "A floating UI that acts like a control surface instead of a static header.",
//     icon: TerminalSquare,
//   },
//   {
//     title: "Reactive data web",
//     text: "Connected nodes and signal lines create a living system behind the content.",
//     icon: CircuitBoard,
//   },
//   {
//     title: "Adaptive focus",
//     text: "The layout subtly deforms around pointer movement to feel physically present.",
//     icon: Orbit,
//   },
// ];

// const pipeline = [
//   {
//     step: "01",
//     title: "Awaken",
//     desc: "The system boots with soft light, moving particles, and depth cues.",
//   },
//   {
//     step: "02",
//     title: "Weave",
//     desc: "Cards, rings, and lines synchronize into a coherent spatial grid.",
//   },
//   {
//     step: "03",
//     title: "Bend",
//     desc: "Sections tilt, compress, and stretch as the page scrolls.",
//   },
//   {
//     step: "04",
//     title: "Resolve",
//     desc: "A final reveal anchors the motion with a clean, premium end-state.",
//   },
// ];

// function usePointerSpring() {
//   const x = useMotionValue(0);
//   const y = useMotionValue(0);
//   const sx = useSpring(x, { stiffness: 120, damping: 18, mass: 0.6 });
//   const sy = useSpring(y, { stiffness: 120, damping: 18, mass: 0.6 });

//   useEffect(() => {
//     const onMove = (e) => {
//       x.set((e.clientX / window.innerWidth - 0.5) * 2);
//       y.set((e.clientY / window.innerHeight - 0.5) * 2);
//     };

//     window.addEventListener("pointermove", onMove);
//     return () => window.removeEventListener("pointermove", onMove);
//   }, [x, y]);

//   return { x: sx, y: sy };
// }

// function FloatingGlyph({ position, hue = 190, scale = 1 }) {
//   const ref = useRef(null);

//   useFrame((state) => {
//     if (!ref.current) return;

//     ref.current.rotation.x =
//       Math.sin(state.clock.elapsedTime * 0.45 + position[0]) * 0.25;
//     ref.current.rotation.y = state.clock.elapsedTime * 0.22 + position[1];
//     ref.current.position.y =
//       position[1] +
//       Math.sin(state.clock.elapsedTime * 1.1 + position[0]) * 0.14;
//   });

//   return (
//     <group ref={ref} position={position} scale={scale}>
//       <Float speed={1.7} rotationIntensity={1.1} floatIntensity={1.6}>
//         <RoundedBox args={[0.75, 0.75, 0.75]} radius={0.16} smoothness={10}>
//           <MeshDistortMaterial
//             color={`hsl(${hue}, 85%, 62%)`}
//             roughness={0.15}
//             metalness={0.7}
//             distort={0.28}
//             speed={2.2}
//           />
//         </RoundedBox>
//       </Float>
//     </group>
//   );
// }

// function SignalWeb() {
//   const ref = useRef(null);

//   const nodes = useMemo(
//     () => [
//       [-2.2, 0.9, -0.6],
//       [-1.1, -0.15, 0.3],
//       [0.2, 0.55, -0.2],
//       [1.1, -0.4, 0.5],
//       [2.0, 0.8, -0.4],
//       [0.2, -1.2, 0.2],
//     ],
//     []
//   );

//   useFrame((state) => {
//     if (!ref.current) return;
//     ref.current.rotation.z = Math.sin(state.clock.elapsedTime * 0.22) * 0.12;
//     ref.current.rotation.x = Math.sin(state.clock.elapsedTime * 0.17) * 0.08;
//   });

//   return (
//     <group ref={ref}>
//       {nodes.map((p, i) => (
//         <mesh key={i} position={p}>
//           <icosahedronGeometry args={[0.12, 1]} />
//           <meshStandardMaterial
//             color={i % 2 === 0 ? "#9bdcf9" : "#d38cff"}
//             roughness={0.15}
//             metalness={0.8}
//           />
//         </mesh>
//       ))}

//       {nodes.map((p, i) =>
//         nodes.slice(i + 1, i + 3).map((q, j) => (
//           <Line
//             key={`${i}-${j}`}
//             points={[new THREE.Vector3(...p), new THREE.Vector3(...q)]}
//             color={i % 2 === 0 ? "#88e7ff" : "#f3a6ff"}
//             lineWidth={1.1}
//             transparent
//             opacity={0.38}
//           />
//         ))
//       )}
//     </group>
//   );
// }

// function Scene3D() {
//   const { x, y } = usePointerSpring();
//   const bgX = useTransform(x, [-1, 1], [-0.4, 0.4]);
//   const bgY = useTransform(y, [-1, 1], [0.25, -0.25]);

//   return (
//     <motion.div className="absolute inset-0" style={{ x: bgX, y: bgY }}>
//       <Canvas camera={{ position: [0, 0, 7], fov: 50 }} dpr={[1, 2]}>
//         <color attach="background" args={["#04050a"]} />
//         <fog attach="fog" args={["#04050a", 6, 14]} />
//         <ambientLight intensity={0.55} />
//         <directionalLight position={[4, 7, 4]} intensity={1.6} color="#bfefff" />
//         <pointLight position={[-4, -2, 4]} intensity={1.4} color="#ff7be8" />

//         <Suspense fallback={null}>
//           <Environment preset="city" />
//           <Sparkles
//             count={120}
//             size={2.2}
//             speed={0.5}
//             opacity={0.35}
//             scale={[10, 6, 10]}
//             color="#9beaff"
//           />
//           <SignalWeb />
//           <FloatingGlyph position={[-2.9, 1.4, -1.8]} hue={195} scale={0.9} />
//           <FloatingGlyph position={[2.5, 1.2, -1.4]} hue={302} scale={0.8} />
//           <FloatingGlyph position={[-1.3, -1.8, -1.7]} hue={230} scale={0.7} />
//           <FloatingGlyph position={[1.9, -1.7, -1.9]} hue={170} scale={1.0} />

//           <mesh position={[0, 0, 0]}>
//             <torusKnotGeometry args={[1.04, 0.26, 220, 18]} />
//             <meshStandardMaterial
//               color="#ffffff"
//               roughness={0.12}
//               metalness={1}
//               emissive="#0a1225"
//               emissiveIntensity={0.8}
//             />
//           </mesh>

//           <mesh position={[0, 0, 0]}>
//             <torusKnotGeometry args={[1.38, 0.06, 180, 10]} />
//             <meshStandardMaterial
//               color="#78dfff"
//               roughness={0.2}
//               metalness={0.7}
//               emissive="#71e6ff"
//               emissiveIntensity={0.55}
//             />
//           </mesh>

//           <Text
//             position={[0, -2.6, 0]}
//             fontSize={0.22}
//             color="#f5fbff"
//             anchorX="center"
//             anchorY="middle"
//           >
//             Spatial operating system
//           </Text>

//           <OrbitControls enableZoom={false} enablePan={false} autoRotate autoRotateSpeed={0.45} />
//         </Suspense>
//       </Canvas>
//     </motion.div>
//   );
// }

// function MotionCard({ title, text, icon: Icon, index }) {
//   const { x, y } = usePointerSpring();
//   const rx = useTransform(y, [-1, 1], [4, -4]);
//   const ry = useTransform(x, [-1, 1], [-5, 5]);

//   return (
//     <motion.div
//       whileHover={{ y: -10, scale: 1.01 }}
//       style={{
//         rotateX: rx,
//         rotateY: ry,
//         transformStyle: "preserve-3d",
//       }}
//       transition={{ type: "spring", stiffness: 200, damping: 18 }}
//       className="relative overflow-hidden rounded-[28px] border border-white/10 bg-white/5 p-5 shadow-[0_24px_70px_rgba(0,0,0,.28)] backdrop-blur-xl"
//     >
//       <div className="absolute inset-0 bg-[radial-gradient(circle_at_var(--mx,50%)_var(--my,50%),rgba(123,229,255,.16),transparent_35%)] opacity-0 transition-opacity duration-300 hover:opacity-100" />
//       <div className="relative z-10">
//         <div className="mb-4 flex h-12 w-12 items-center justify-center rounded-2xl bg-white/7 ring-1 ring-white/10">
//           <Icon className="h-5 w-5 text-cyan-200" />
//         </div>
//         <div className="flex items-center justify-between gap-4">
//           <h3 className="text-lg font-semibold">{title}</h3>
//           <span className="text-xs uppercase tracking-[0.35em] text-white/35">
//             0{index + 1}
//           </span>
//         </div>
//         <p className="mt-3 text-sm leading-6 text-white/65">{text}</p>
//       </div>
//     </motion.div>
//   );
// }

// function AnimatedCodeWithMeSample() {
//   const { scrollYProgress } = useScroll();
//   const pageScale = useTransform(scrollYProgress, [0, 1], [1, 0.92]);
//   const pageOpacity = useTransform(scrollYProgress, [0, 0.16, 1], [1, 1, 0.96]);
//   const headerBlur = useTransform(scrollYProgress, [0, 0.2], [0, 12]);
//   const backdropBlur = useTransform(
//     headerBlur,
//     (v) => `blur(${v}px)`
//   );

//   const [mode, setMode] = useState("calm");
//   const [seed, setSeed] = useState(0);

//   useEffect(() => {
//     const interval = setInterval(() => {
//       setSeed((v) => (v + 1) % 10000);
//     }, 1600);

//     return () => clearInterval(interval);
//   }, []);

//   const headline =
//     mode === "calm"
//       ? "A spatial interface that breathes."
//       : "The interface has broken its own frame.";

//   const subline =
//     mode === "calm"
//       ? "This page is designed like a living machine: a 3D nucleus, a data web, and controls that act like instruments instead of buttons."
//       : "In surge mode, the scene tightens, contrast spikes, and the whole composition behaves like a controlled fault event.";

//   return (
//     <div
//       className={`min-h-screen overflow-x-hidden text-white ${mode === "surge" ? "bg-[#020308]" : "bg-[#04050a]"
//         }`}
//     >
//       <Scene3D />

//       <motion.div
//         className="pointer-events-none fixed inset-0 z-[1]"
//         style={{
//           background:
//             "radial-gradient(circle at 20% 15%, rgba(123,229,255,.12), transparent 26%), radial-gradient(circle at 82% 22%, rgba(221,137,255,.10), transparent 24%), radial-gradient(circle at 50% 90%, rgba(122,255,203,.08), transparent 22%)",
//           opacity: mode === "surge" ? 0.85 : 0.7,
//         }}
//       />

//       <motion.main
//         style={{ scale: pageScale, opacity: pageOpacity }}
//         className="relative z-10 mx-auto max-w-7xl px-5 py-5 md:px-8"
//       >
//         <motion.header
//           style={{
//             backdropFilter: backdropBlur,
//           }}
//           className="sticky top-4 z-30 flex items-center justify-between gap-4 rounded-full border border-white/10 bg-white/5 px-4 py-3 shadow-[0_18px_70px_rgba(0,0,0,.32)] backdrop-blur-xl"
//         >
//           <div className="flex items-center gap-3">
//             <div className="grid h-10 w-10 place-items-center rounded-2xl bg-cyan-300/15 ring-1 ring-cyan-200/15">
//               <Cpu className="h-5 w-5 text-cyan-200" />
//             </div>
//             <div>
//               <div className="text-sm font-semibold tracking-wide">SPATIAL // OS</div>
//               <div className="text-xs text-white/50">advanced motion surface</div>
//             </div>
//           </div>

//           <div className="hidden items-center gap-5 md:flex">
//             {stats.map(([k, v]) => (
//               <div key={k} className="text-right">
//                 <div className="text-[10px] uppercase tracking-[0.35em] text-white/30">
//                   {k}
//                 </div>
//                 <div className="text-sm font-medium text-white/85">{v}</div>
//               </div>
//             ))}
//           </div>

//           <div className="flex items-center gap-2">
//             <button
//               onClick={() => setMode((m) => (m === "calm" ? "surge" : "calm"))}
//               className="rounded-full border border-white/12 bg-white/6 px-4 py-2 text-sm font-medium text-white/90 transition hover:bg-white/10"
//             >
//               {mode === "calm" ? "Enter surge" : "Stabilize"}
//             </button>
//           </div>
//         </motion.header>

//         <section className="grid gap-12 py-14 md:grid-cols-[1.08fr_.92fr] md:items-center md:py-24">
//           <div className="space-y-7">
//             <motion.div
//               initial={{ opacity: 0, y: 18 }}
//               animate={{ opacity: 1, y: 0 }}
//               className={`inline-flex items-center gap-2 rounded-full border px-4 py-2 text-sm ${mode === "surge"
//                 ? "border-red-300/20 bg-red-400/10 text-red-100"
//                 : "border-cyan-300/20 bg-cyan-300/10 text-cyan-100"
//                 }`}
//             >
//               <Shield className="h-4 w-4" />
//               {mode === "calm" ? "Stable motion matrix" : "Surge state active"}
//             </motion.div>

//             <motion.h1
//               initial={{ opacity: 0, y: 30 }}
//               animate={{ opacity: 1, y: 0 }}
//               transition={{ duration: 0.8 }}
//               className="max-w-3xl text-5xl font-black leading-[0.92] tracking-[-0.06em] md:text-7xl"
//             >
//               {headline}
//               <span
//                 className={`mt-4 block ${mode === "surge" ? "text-red-200" : "text-cyan-200"
//                   }`}
//               >
//                 Built like a machine.
//               </span>
//             </motion.h1>

//             <motion.p
//               initial={{ opacity: 0, y: 20 }}
//               animate={{ opacity: 1, y: 0 }}
//               transition={{ duration: 0.8, delay: 0.08 }}
//               className="max-w-2xl text-base leading-8 text-white/68 md:text-lg"
//             >
//               {subline}
//             </motion.p>

//             <div className="flex flex-wrap gap-3">
//               <button
//                 onClick={() => setMode("surge")}
//                 className="group inline-flex items-center gap-2 rounded-full bg-white px-5 py-3 text-sm font-semibold text-slate-950 shadow-[0_0_40px_rgba(255,255,255,.08)] transition hover:translate-y-[-2px]"
//               >
//                 Launch scene
//                 <ArrowRight className="h-4 w-4 transition group-hover:translate-x-0.5" />
//               </button>

//               <button
//                 onClick={() => setSeed((v) => v + 1)}
//                 className="inline-flex items-center gap-2 rounded-full border border-white/12 bg-white/6 px-5 py-3 text-sm font-semibold text-white/90 transition hover:bg-white/10"
//               >
//                 Reroll signal
//                 <SparklesIcon className="h-4 w-4" />
//               </button>
//             </div>

//             <div className="grid gap-3 sm:grid-cols-2 xl:grid-cols-4">
//               {[
//                 "Depth-aware UI",
//                 "Tilt + orbit",
//                 "Living data web",
//                 "Scroll choreography",
//               ].map((item) => (
//                 <div
//                   key={item}
//                   className="rounded-2xl border border-white/8 bg-white/5 px-4 py-3 text-sm text-white/80 backdrop-blur-xl"
//                 >
//                   {item}
//                 </div>
//               ))}
//             </div>
//           </div>

//           <motion.div
//             className="relative mx-auto w-full max-w-2xl"
//             animate={
//               mode === "surge"
//                 ? { rotate: [-0.5, 0.7, -0.2], y: [0, -10, 0] }
//                 : { rotate: 0, y: 0 }
//             }
//             transition={{ duration: 5.5, repeat: Infinity, ease: "easeInOut" }}
//           >
//             <div
//               className={`absolute inset-0 rounded-[32px] blur-3xl ${mode === "surge" ? "bg-red-500/20" : "bg-cyan-400/20"
//                 }`}
//             />
//             <div className="relative overflow-hidden rounded-[32px] border border-white/10 bg-white/6 p-5 shadow-[0_30px_100px_rgba(0,0,0,.4)] backdrop-blur-2xl md:p-6">
//               <div className="flex items-center justify-between text-xs text-white/45">
//                 <span>Live synthesis field</span>
//                 <span>seed {seed}</span>
//               </div>

//               <div className="mt-4 grid gap-4 md:grid-cols-[1.08fr_.92fr]">
//                 <div className="rounded-[26px] border border-white/10 bg-slate-950/45 p-4">
//                   <div className="mb-4 flex items-center gap-2 text-sm text-cyan-100">
//                     <Waves className="h-4 w-4" />
//                     Nucleus
//                   </div>
//                   <div className="h-[420px] overflow-hidden rounded-[24px] bg-black/20">
//                     <Scene3D />
//                   </div>
//                 </div>

//                 <div className="flex flex-col gap-4">
//                   <div
//                     className={`rounded-[26px] border p-5 ${mode === "surge"
//                       ? "border-red-300/15 bg-red-500/10"
//                       : "border-white/10 bg-slate-950/45"
//                       }`}
//                   >
//                     <div className="text-xs uppercase tracking-[0.35em] text-white/35">
//                       Telemetry
//                     </div>
//                     <div className="mt-3 text-4xl font-black">
//                       {mode === "surge" ? "07%" : "93%"}
//                     </div>
//                     <p className="mt-3 text-sm leading-6 text-white/65">
//                       A system readout that changes tone based on the active state.
//                     </p>
//                   </div>

//                   <div className="rounded-[26px] border border-white/10 bg-gradient-to-br from-cyan-400/10 to-fuchsia-500/10 p-5">
//                     <div className="text-xs uppercase tracking-[0.35em] text-white/35">
//                       Behavior
//                     </div>
//                     <div className="mt-3 text-lg font-semibold">
//                       Cursor pressure, 3D drift, and scene tilt.
//                     </div>
//                     <p className="mt-3 text-sm leading-6 text-white/65">
//                       This page is built to feel like a live instrument rather than a
//                       static layout.
//                     </p>
//                   </div>
//                 </div>
//               </div>
//             </div>
//           </motion.div>
//         </section>

//         <section className="pb-12 md:pb-20">
//           <div className="mb-6 flex items-end justify-between gap-4">
//             <div>
//               <div className="text-sm uppercase tracking-[0.35em] text-white/35">
//                 Capability stack
//               </div>
//               <h2 className="mt-2 text-3xl font-bold md:text-4xl">
//                 Designed like a control surface.
//               </h2>
//             </div>
//             <div className="hidden text-sm text-white/50 md:block">
//               Every card participates in the motion language.
//             </div>
//           </div>

//           <div className="grid gap-5 md:grid-cols-2 xl:grid-cols-4">
//             {capabilities.map((item, index) => (
//               <MotionCard
//                 key={item.title}
//                 index={index}
//                 title={item.title}
//                 text={item.text}
//                 icon={item.icon}
//               />
//             ))}
//           </div>
//         </section>

//         <section className="grid gap-6 pb-12 lg:grid-cols-[1.05fr_.95fr]">
//           <motion.div
//             initial={{ opacity: 0, y: 30 }}
//             whileInView={{ opacity: 1, y: 0 }}
//             viewport={{ once: true, amount: 0.25 }}
//             transition={{ duration: 0.75 }}
//             className="rounded-[32px] border border-white/10 bg-white/6 p-6 shadow-[0_24px_80px_rgba(0,0,0,.28)] backdrop-blur-xl md:p-8"
//           >
//             <div className="text-sm uppercase tracking-[0.35em] text-white/35">
//               Motion narrative
//             </div>
//             <div className="mt-3 text-3xl font-bold">
//               A page that evolves as you move through it.
//             </div>

//             <div className="mt-8 space-y-4">
//               {pipeline.map((item) => (
//                 <motion.div
//                   key={item.step}
//                   whileHover={{ x: 10, scale: 1.01 }}
//                   className="flex items-start gap-4 rounded-[24px] border border-white/8 bg-slate-950/35 p-4"
//                 >
//                   <div className="grid h-12 w-12 shrink-0 place-items-center rounded-2xl bg-white/8 text-sm font-bold text-cyan-100">
//                     {item.step}
//                   </div>
//                   <div>
//                     <div className="text-lg font-semibold">{item.title}</div>
//                     <div className="mt-1 text-sm leading-6 text-white/65">
//                       {item.desc}
//                     </div>
//                   </div>
//                 </motion.div>
//               ))}
//             </div>
//           </motion.div>

//           <motion.div
//             initial={{ opacity: 0, y: 30 }}
//             whileInView={{ opacity: 1, y: 0 }}
//             viewport={{ once: true, amount: 0.25 }}
//             transition={{ duration: 0.85, delay: 0.05 }}
//             className={`rounded-[32px] border p-6 shadow-[0_24px_80px_rgba(0,0,0,.28)] backdrop-blur-xl md:p-8 ${mode === "surge"
//               ? "border-red-300/20 bg-red-500/10"
//               : "border-white/10 bg-gradient-to-br from-cyan-400/10 via-white/5 to-fuchsia-500/10"
//               }`}
//           >
//             <div className="text-sm uppercase tracking-[0.35em] text-white/35">
//               Final chamber
//             </div>
//             <div className="mt-3 text-3xl font-bold">
//               A reveal that holds the entire composition together.
//             </div>
//             <p className="mt-4 text-sm leading-7 text-white/66">
//               The visual system uses depth, 3D geometry, flicker, and state changes so
//               the page feels engineered rather than merely animated.
//             </p>

//             <div className="mt-6 grid gap-3 sm:grid-cols-2">
//               {[
//                 ["Physics", "Spring motion and orbit rotation."],
//                 ["Depth", "Layered transparency and blur."],
//                 ["Surprise", "A mode that changes the whole page."],
//                 ["Finish", "A futuristic operating-system feel."],
//               ].map(([a, b]) => (
//                 <div key={a} className="rounded-[22px] border border-white/8 bg-slate-950/35 p-4">
//                   <div className="text-base font-semibold">{a}</div>
//                   <div className="mt-1 text-sm leading-6 text-white/65">{b}</div>
//                 </div>
//               ))}
//             </div>

//             <div className="mt-6 rounded-[24px] border border-white/10 bg-white/5 p-4 text-sm text-white/75">
//               Use the buttons to toggle between calm and surge states. The scene, panels,
//               and aura all shift together.
//             </div>
//           </motion.div>
//         </section>
//       </motion.main>

//       <style>{`
//         ::selection { background: rgba(123,229,255,.30); color: white; }
//       `}</style>
//     </div>
//   );
// }

// export default AnimatedCodeWithMeSample;































import React, { useEffect, useMemo, useRef, useState } from "react";
import {
  ArrowRight,
  Cpu,
  Gauge,
  Layers,
  Orbit,
  PanelLeft,
  ScanSearch,
  Sparkles,
  TerminalSquare,
  Wand2,
  Zap,
} from "lucide-react";
import { useMotionValue, useTransform, motion, useSpring } from "framer-motion";

const codeSnippets = [
  "const universe = await compileDream();",
  "motion.engine({ parallax: 3.8, gravity: 0.12 });",
  "<Portal depth={Infinity} />",
  "noiseField.orbit({ frequency: 'ultra' });",
  "cursor.attune({ radius: 240, magnet: true });",
  "render(scene, { style: 'holographic' });",
  "timeline.scrub('emotion');",
];

const features = [
  {
    title: "Holographic Depth",
    text: "Multiple glowing planes, blur layers, and parallax shadows create a fake-3D stage.",
    icon: Layers,
  },
  {
    title: "Magnetic UI Physics",
    text: "Panels and actions bend toward the cursor with spring-based motion.",
    icon: Orbit,
  },
  {
    title: "Signal Constellations",
    text: "A live particle web connects itself into a soft, reactive network.",
    icon: ScanSearch,
  },
  {
    title: "Text Morph Engine",
    text: "Headlines glitch, fragments float, and labels transform instead of just fading.",
    icon: Wand2,
  },
];

const stageCards = [
  ["01", "Ignition", "The screen wakes up with particles, glow, and motion bias."],
  ["02", "Orbit", "All surfaces respond to pointer movement and depth shifts."],
  ["03", "Portal", "A synthetic control room opens with layered glass and light."],
];

function useMagnetic(ref, strength = 24) {
  const x = useMotionValue(0);
  const y = useMotionValue(0);
  const springX = useSpring(x, { stiffness: 180, damping: 18 });
  const springY = useSpring(y, { stiffness: 180, damping: 18 });

  useEffect(() => {
    const el = ref.current;
    if (!el) return;

    const handleMove = (e) => {
      const rect = el.getBoundingClientRect();
      const dx = e.clientX - (rect.left + rect.width / 2);
      const dy = e.clientY - (rect.top + rect.height / 2);
      x.set((dx / rect.width) * strength);
      y.set((dy / rect.height) * strength);
    };

    const reset = () => {
      x.set(0);
      y.set(0);
    };

    el.addEventListener("mousemove", handleMove);
    el.addEventListener("mouseleave", reset);
    return () => {
      el.removeEventListener("mousemove", handleMove);
      el.removeEventListener("mouseleave", reset);
    };
  }, [ref, strength, x, y]);

  return { x: springX, y: springY };
}

function MagneticCard({ children, className = "", strength = 18 }) {
  const ref = useRef(null);
  const { x, y } = useMagnetic(ref, strength);
  return (
    <motion.div ref={ref} style={{ x, y }} className={`will-change-transform ${className}`}>
      {children}
    </motion.div>
  );
}


function CodeOrbital() {
  const snippets = useMemo(() => codeSnippets, []);
  const [active, setActive] = useState(0);

  useEffect(() => {
    const id = setInterval(() => setActive((v) => (v + 1) % snippets.length), 1100);
    return () => clearInterval(id);
  }, [snippets.length]);

  return (
    <div className="relative mx-auto flex h-72 w-72 items-center justify-center md:h-96 md:w-96">
      <motion.div
        className="absolute h-44 w-44 rounded-full bg-white/10 blur-2xl"
        animate={{ scale: [1, 1.18, 1], opacity: [0.45, 0.72, 0.45] }}
        transition={{ duration: 4, repeat: Infinity, ease: "easeInOut" }}
      />

      <motion.div
        className="absolute h-64 w-64 rounded-full border border-cyan-300/10"
        animate={{ rotate: 360 }}
        transition={{ duration: 22, repeat: Infinity, ease: "linear" }}
      >
        {[...Array(10)].map((_, i) => (
          <motion.span
            key={i}
            className="absolute left-1/2 top-0 h-3 w-3 -translate-x-1/2 rounded-full bg-cyan-300 shadow-[0_0_20px_rgba(103,232,249,0.9)]"
            style={{ transformOrigin: "50% 128px" }}
            animate={{ scale: [1, 1.8, 1], opacity: [0.35, 1, 0.35] }}
            transition={{ duration: 2.2, repeat: Infinity, delay: i * 0.14, ease: "easeInOut" }}
          />
        ))}
      </motion.div>

      <motion.div
        className="absolute h-52 w-52 rounded-full border border-fuchsia-300/10"
        animate={{ rotate: -360 }}
        transition={{ duration: 28, repeat: Infinity, ease: "linear" }}
      >
        {[...Array(6)].map((_, i) => (
          <motion.span
            key={i}
            className="absolute left-1/2 top-0 h-2.5 w-2.5 -translate-x-1/2 rounded-full bg-fuchsia-300 shadow-[0_0_18px_rgba(232,121,249,0.9)]"
            style={{ transformOrigin: "50% 104px" }}
            animate={{ scale: [1, 1.6, 1], opacity: [0.3, 0.95, 0.3] }}
            transition={{ duration: 2.8, repeat: Infinity, delay: i * 0.22, ease: "easeInOut" }}
          />
        ))}
      </motion.div>

      <motion.div
        key={active}
        initial={{ opacity: 0, y: 14, filter: "blur(8px)" }}
        animate={{ opacity: 1, y: 0, filter: "blur(0px)" }}
        transition={{ duration: 0.4 }}
        className="relative z-10 rounded-3xl border border-white/15 bg-slate-950/55 px-5 py-4 text-center shadow-2xl backdrop-blur-xl"
      >
        <div className="mb-2 text-xs uppercase tracking-[0.45em] text-cyan-200/80">Live fragment</div>
        <div className="max-w-[240px] font-mono text-sm text-white/90 md:text-base">{snippets[active]}</div>
      </motion.div>
    </div>
  );
}

function GlitchTitle({ children }) {
  const text = String(children);
  return (
    <div className="relative inline-block">
      <span className="absolute left-0 top-0 -translate-x-[1px] translate-y-[1px] text-cyan-300/75 blur-[0.3px] select-none">
        {text}
      </span>
      <span className="absolute left-0 top-0 translate-x-[1px] -translate-y-[1px] text-fuchsia-300/70 blur-[0.3px] select-none">
        {text}
      </span>
      <span className="relative">{text}</span>
    </div>
  );
}

function AnimatedCodeWithMeSample() {
  const heroRef = useRef(null);
  const canvasRef = useRef(null);
  const pointerX = useMotionValue(0);
  const pointerY = useMotionValue(0);
  const rotateX = useTransform(pointerY, [-250, 250], [11, -11]);
  const rotateY = useTransform(pointerX, [-250, 250], [-15, 15]);
  const glowX = useTransform(pointerX, [-800, 800], [-16, 16]);
  const glowY = useTransform(pointerY, [-800, 800], [-10, 10]);

  useEffect(() => {
    const onMove = (e) => {
      const x = e.clientX - window.innerWidth / 2;
      const y = e.clientY - window.innerHeight / 2;
      pointerX.set(x);
      pointerY.set(y);
    };
    window.addEventListener("pointermove", onMove);
    return () => window.removeEventListener("pointermove", onMove);
  }, [pointerX, pointerY]);

  useEffect(() => {
    const canvas = canvasRef.current;
    if (!canvas) return;
    const ctx = canvas.getContext("2d");
    let raf = 0;
    const DPR = Math.min(window.devicePixelRatio || 1, 2);
    let w = 0;
    let h = 0;
    let particles = [];

    const resize = () => {
      w = window.innerWidth;
      h = window.innerHeight;
      canvas.width = Math.floor(w * DPR);
      canvas.height = Math.floor(h * DPR);
      canvas.style.width = `${w}px`;
      canvas.style.height = `${h}px`;
      ctx.setTransform(DPR, 0, 0, DPR, 0, 0);
      particles = Array.from({ length: Math.round((w * h) / 18000) }, () => ({
        x: Math.random() * w,
        y: Math.random() * h,
        vx: (Math.random() - 0.5) * 0.34,
        vy: (Math.random() - 0.5) * 0.34,
        r: 0.6 + Math.random() * 1.7,
      }));
    };

    const draw = () => {
      ctx.clearRect(0, 0, w, h);

      const g1 = ctx.createRadialGradient(w * 0.25, h * 0.2, 20, w * 0.45, h * 0.45, Math.max(w, h) * 0.8);
      g1.addColorStop(0, "rgba(34,211,238,0.18)");
      g1.addColorStop(0.35, "rgba(168,85,247,0.1)");
      g1.addColorStop(1, "rgba(0,0,0,0)");
      ctx.fillStyle = g1;
      ctx.fillRect(0, 0, w, h);

      for (const p of particles) {
        p.x += p.vx;
        p.y += p.vy;
        if (p.x < -20) p.x = w + 20;
        if (p.x > w + 20) p.x = -20;
        if (p.y < -20) p.y = h + 20;
        if (p.y > h + 20) p.y = -20;
      }

      for (let i = 0; i < particles.length; i++) {
        const a = particles[i];
        for (let j = i + 1; j < particles.length; j++) {
          const b = particles[j];
          const dx = a.x - b.x;
          const dy = a.y - b.y;
          const dist = Math.hypot(dx, dy);
          if (dist < 115) {
            ctx.strokeStyle = `rgba(148, 163, 184, ${0.1 * (1 - dist / 115)})`;
            ctx.lineWidth = 1;
            ctx.beginPath();
            ctx.moveTo(a.x, a.y);
            ctx.lineTo(b.x, b.y);
            ctx.stroke();
          }
        }
      }

      for (const p of particles) {
        ctx.beginPath();
        ctx.fillStyle = "rgba(255,255,255,0.75)";
        ctx.arc(p.x, p.y, p.r, 0, Math.PI * 2);
        ctx.fill();
      }

      raf = requestAnimationFrame(draw);
    };

    resize();
    draw();
    window.addEventListener("resize", resize);
    return () => {
      cancelAnimationFrame(raf);
      window.removeEventListener("resize", resize);
    };
  }, []);

  return (
    <div className="min-h-screen overflow-hidden bg-[#050816] text-white">
      <canvas ref={canvasRef} className="pointer-events-none fixed inset-0 z-0" />

      <motion.div
        className="pointer-events-none fixed inset-0 z-[1] opacity-70"
        style={{
          background:
            "radial-gradient(circle at 20% 20%, rgba(34,211,238,0.18), transparent 26%), radial-gradient(circle at 80% 25%, rgba(168,85,247,0.16), transparent 24%), radial-gradient(circle at 50% 80%, rgba(59,130,246,0.14), transparent 22%)",
          x: glowX,
          y: glowY,
        }}
      />

      <div className="pointer-events-none fixed inset-0 z-[1] opacity-25 mix-blend-screen">
        <motion.div
          className="absolute -left-24 top-20 h-72 w-72 rounded-full bg-cyan-300 blur-3xl"
          animate={{ x: [0, 50, 0], y: [0, 18, 0], scale: [1, 1.15, 1] }}
          transition={{ duration: 14, repeat: Infinity, ease: "easeInOut" }}
        />
        <motion.div
          className="absolute right-0 top-10 h-80 w-80 rounded-full bg-fuchsia-400 blur-3xl"
          animate={{ x: [0, -40, 0], y: [0, 24, 0], scale: [1, 1.08, 1] }}
          transition={{ duration: 16, repeat: Infinity, ease: "easeInOut" }}
        />
      </div>

      <main className="relative z-10 mx-auto max-w-7xl px-6 py-8 md:px-10">
        <header className="flex items-center justify-between rounded-full border border-white/10 bg-white/5 px-5 py-3 backdrop-blur-xl">
          <div className="flex items-center gap-3">
            <div className="grid h-10 w-10 place-items-center rounded-2xl bg-cyan-400/15 ring-1 ring-cyan-300/20">
              <Cpu className="h-5 w-5 text-cyan-300" />
            </div>
            <div>
              <div className="text-sm font-semibold tracking-wide">Quantum Code Nebula</div>
              <div className="text-xs text-white/55">cinematic motion prototype</div>
            </div>
          </div>

          <div className="hidden items-center gap-4 md:flex">
            <span className="text-sm text-white/60">Built from the language of animated coding tutorials</span>
            <button className="rounded-full border border-white/15 bg-white/8 px-4 py-2 text-sm font-medium text-white/90 transition hover:bg-white/12">
              Enter portal
            </button>
          </div>
        </header>

        <section ref={heroRef} className="grid gap-12 py-16 md:grid-cols-2 md:items-center md:py-24">
          <div className="space-y-6">
            <motion.div
              initial={{ opacity: 0, y: 18 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ duration: 0.7 }}
              className="inline-flex items-center gap-2 rounded-full border border-cyan-300/20 bg-cyan-300/10 px-4 py-2 text-sm text-cyan-100"
            >
              <Zap className="h-4 w-4" />
              Advanced animation prototype
            </motion.div>

            <motion.h1
              initial={{ opacity: 0, y: 26 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ duration: 0.85, delay: 0.1 }}
              className="max-w-2xl text-5xl font-black leading-[0.9] tracking-tight md:text-7xl"
            >
              <GlitchTitle>Not a website.</GlitchTitle>
              <span className="block text-cyan-300">A compiled atmosphere.</span>
            </motion.h1>

            <motion.p
              initial={{ opacity: 0, y: 16 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ duration: 0.75, delay: 0.2 }}
              className="max-w-xl text-base leading-7 text-white/70 md:text-lg"
            >
              This version pushes further into a cinematic, futuristic style: layered glow, fake depth,
              kinetic code fragments, magnetic controls, and a portal-like center panel that feels alive.
            </motion.p>

            <motion.div
              initial={{ opacity: 0, y: 16 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ duration: 0.75, delay: 0.3 }}
              className="flex flex-wrap gap-4"
            >
              <MagneticCard className="rounded-full" strength={22}>
                <button className="group inline-flex items-center gap-2 rounded-full bg-white px-5 py-3 text-sm font-semibold text-slate-950 shadow-[0_0_40px_rgba(255,255,255,0.12)] transition">
                  Start sequence
                  <ArrowRight className="h-4 w-4 transition group-hover:translate-x-0.5" />
                </button>
              </MagneticCard>

              <MagneticCard className="rounded-full" strength={16}>
                <button className="inline-flex items-center gap-2 rounded-full border border-white/15 bg-white/7 px-5 py-3 text-sm font-semibold text-white/90 backdrop-blur-xl transition hover:bg-white/12">
                  Scrub timeline
                </button>
              </MagneticCard>
            </motion.div>
          </div>

          <motion.div style={{ rotateX, rotateY, transformStyle: "preserve-3d" }} className="relative mx-auto w-full max-w-xl">
            <motion.div
              className="absolute inset-0 rounded-[2rem] bg-gradient-to-br from-cyan-400/25 via-transparent to-fuchsia-500/20 blur-3xl"
              style={{ x: glowX, y: glowY }}
            />
            <div className="relative rounded-[2rem] border border-white/10 bg-white/6 p-5 shadow-2xl backdrop-blur-2xl md:p-6">
              <div className="mb-5 flex items-center justify-between text-xs text-white/55">
                <span>Motion engine: active</span>
                <span>48fps dream state</span>
              </div>

              <div className="grid gap-4 md:grid-cols-[1.1fr_0.9fr]">
                <div className="rounded-[1.7rem] border border-white/10 bg-slate-950/55 p-5">
                  <div className="mb-6 flex items-center gap-2 text-sm text-cyan-100">
                    <TerminalSquare className="h-4 w-4" />
                    Orbital terminal
                  </div>
                  <CodeOrbital />
                </div>

                <div className="flex flex-col gap-4">
                  <motion.div
                    className="rounded-[1.7rem] border border-white/10 bg-slate-950/55 p-5"
                    animate={{ y: [0, -8, 0] }}
                    transition={{ duration: 5, repeat: Infinity, ease: "easeInOut" }}
                  >
                    <div className="mb-2 text-xs uppercase tracking-[0.35em] text-white/45">Signal</div>
                    <div className="text-3xl font-black">∞</div>
                    <div className="mt-2 text-sm text-white/65">Interlocks with every pointer move.</div>
                  </motion.div>

                  <motion.div
                    className="rounded-[1.7rem] border border-white/10 bg-gradient-to-br from-cyan-400/10 to-fuchsia-500/10 p-5"
                    animate={{ rotate: [0, 1.8, 0] }}
                    transition={{ duration: 7, repeat: Infinity, ease: "easeInOut" }}
                  >
                    <div className="mb-2 text-xs uppercase tracking-[0.35em] text-white/45">Status</div>
                    <div className="text-lg font-semibold">Unexpected visuals online</div>
                    <div className="mt-2 text-sm text-white/65">Not a template. Not a normal hero. More like a machine dream.</div>
                  </motion.div>
                </div>
              </div>
            </div>
          </motion.div>
        </section>

        <section className="pb-12 md:pb-20">
          <div className="mb-6 flex items-end justify-between gap-4">
            <div>
              <div className="text-sm uppercase tracking-[0.35em] text-white/40">Experience layers</div>
              <h2 className="mt-2 text-3xl font-bold md:text-4xl">The motion keeps changing style.</h2>
            </div>
            <div className="hidden text-sm text-white/55 md:block">Hover the panels to feel the pull.</div>
          </div>

          <div className="grid gap-5 md:grid-cols-2 xl:grid-cols-4">
            {features.map((item, i) => {
              const Icon = item.icon;
              return (
                <MagneticCard key={item.title} className="h-full" strength={12 + i * 2}>
                  <motion.article
                    whileHover={{ y: -10, scale: 1.02 }}
                    className="group h-full rounded-[1.8rem] border border-white/10 bg-white/6 p-5 shadow-lg backdrop-blur-xl"
                  >
                    <div className="mb-4 flex h-12 w-12 items-center justify-center rounded-2xl bg-white/8 ring-1 ring-white/10">
                      <Icon className="h-5 w-5 text-cyan-200" />
                    </div>
                    <h3 className="text-xl font-semibold">{item.title}</h3>
                    <p className="mt-3 text-sm leading-6 text-white/65">{item.text}</p>
                    <motion.div
                      className="mt-6 h-px w-full bg-gradient-to-r from-transparent via-cyan-200/50 to-transparent"
                      initial={{ scaleX: 0.15, opacity: 0.2 }}
                      whileHover={{ scaleX: 1, opacity: 1 }}
                      transition={{ duration: 0.5 }}
                    />
                  </motion.article>
                </MagneticCard>
              );
            })}
          </div>
        </section>

        <section className="grid gap-6 pb-20 lg:grid-cols-[1.2fr_0.8fr]">
          <motion.div
            initial={{ opacity: 0, y: 20 }}
            whileInView={{ opacity: 1, y: 0 }}
            viewport={{ once: true, amount: 0.3 }}
            transition={{ duration: 0.7 }}
            className="rounded-[2rem] border border-white/10 bg-white/6 p-6 backdrop-blur-xl md:p-8"
          >
            <div className="text-sm uppercase tracking-[0.35em] text-white/40">Build sequence</div>
            <div className="mt-3 text-3xl font-bold">A three-stage visual story.</div>
            <div className="mt-8 grid gap-4">
              {stageCards.map(([n, title, text]) => (
                <motion.div
                  key={n}
                  whileHover={{ x: 10 }}
                  className="flex items-start gap-4 rounded-[1.4rem] border border-white/8 bg-slate-950/35 p-4"
                >
                  <div className="grid h-12 w-12 shrink-0 place-items-center rounded-2xl bg-white/8 text-sm font-bold text-cyan-200">
                    {n}
                  </div>
                  <div>
                    <div className="text-lg font-semibold">{title}</div>
                    <div className="mt-1 text-sm leading-6 text-white/65">{text}</div>
                  </div>
                </motion.div>
              ))}
            </div>
          </motion.div>

          <motion.div
            initial={{ opacity: 0, y: 20 }}
            whileInView={{ opacity: 1, y: 0 }}
            viewport={{ once: true, amount: 0.3 }}
            transition={{ duration: 0.75, delay: 0.1 }}
            className="rounded-[2rem] border border-white/10 bg-gradient-to-br from-cyan-400/12 via-white/6 to-fuchsia-500/12 p-6 backdrop-blur-xl md:p-8"
          >
            <div className="text-sm uppercase tracking-[0.35em] text-white/40">Live atmosphere</div>
            <div className="mt-3 text-3xl font-bold">A stage that never stays still.</div>
            <p className="mt-4 text-sm leading-6 text-white/65">
              The composition is designed to feel more like a futuristic coding intro sequence than a normal tutorial page.
            </p>
            <div className="mt-6 grid gap-3">
              {[
                "Adaptive glow reacts to the cursor",
                "Orbit rings spin at different speeds",
                "Particles connect into constellations",
                "Glass layers create real depth",
              ].map((t) => (
                <div key={t} className="flex items-center gap-3 rounded-2xl border border-white/8 bg-slate-950/35 px-4 py-3 text-sm text-white/75">
                  <Sparkles className="h-4 w-4 text-cyan-200" />
                  {t}
                </div>
              ))}
            </div>
          </motion.div>
        </section>

        <section className="pb-20">
          <div className="grid gap-6 lg:grid-cols-[0.9fr_1.1fr]">
            <motion.div
              initial={{ opacity: 0, y: 24 }}
              whileInView={{ opacity: 1, y: 0 }}
              viewport={{ once: true, amount: 0.25 }}
              transition={{ duration: 0.7 }}
              className="rounded-[2rem] border border-white/10 bg-white/6 p-6 backdrop-blur-xl md:p-8"
            >
              <div className="flex items-center gap-2 text-sm uppercase tracking-[0.35em] text-white/40">
                <PanelLeft className="h-4 w-4" />
                Control deck
              </div>
              <div className="mt-3 text-3xl font-bold">Every card feels tactile.</div>
              <p className="mt-4 text-sm leading-6 text-white/65">
                Buttons, labels, and blocks react with spring motion to create a premium, almost physical interface.
              </p>
              <div className="mt-6 flex flex-wrap gap-3">
                {["Glass", "Orbit", "Noise", "Depth", "Magnetism"].map((tag) => (
                  <span key={tag} className="rounded-full border border-white/10 bg-white/7 px-4 py-2 text-sm text-white/80">
                    {tag}
                  </span>
                ))}
              </div>
            </motion.div>

            <motion.div
              initial={{ opacity: 0, y: 24 }}
              whileInView={{ opacity: 1, y: 0 }}
              viewport={{ once: true, amount: 0.25 }}
              transition={{ duration: 0.8, delay: 0.08 }}
              className="rounded-[2rem] border border-white/10 bg-slate-950/40 p-6 backdrop-blur-xl md:p-8"
            >
              <div className="flex items-center justify-between">
                <div>
                  <div className="text-sm uppercase tracking-[0.35em] text-white/40">Final reveal</div>
                  <h3 className="mt-2 text-3xl font-bold">A landing page that feels alive.</h3>
                </div>
                <motion.div
                  className="grid h-14 w-14 place-items-center rounded-2xl bg-cyan-300/15 ring-1 ring-cyan-200/20"
                  animate={{ rotate: [0, 4, -4, 0] }}
                  transition={{ duration: 8, repeat: Infinity, ease: "easeInOut" }}
                >
                  <Gauge className="h-6 w-6 text-cyan-200" />
                </motion.div>
              </div>

              <div className="mt-6 grid gap-4 sm:grid-cols-2">
                {[
                  ["Physics", "Spring motion and magnetic offset."],
                  ["Cinematics", "Layered glow and deep contrast."],
                  ["Surprise", "Non-standard motion composition."],
                  ["Feel", "A futuristic control room vibe."],
                ].map(([a, b]) => (
                  <div key={a} className="rounded-[1.4rem] border border-white/8 bg-white/6 p-4">
                    <div className="text-lg font-semibold">{a}</div>
                    <div className="mt-1 text-sm leading-6 text-white/65">{b}</div>
                  </div>
                ))}
              </div>

              <div className="mt-6 rounded-[1.5rem] border border-white/10 bg-gradient-to-r from-cyan-400/12 to-fuchsia-500/12 p-4 text-sm text-white/75">
                The center panel can be extended into a scroll-driven story, a 3D portfolio, or a full tutorial-style showcase.
              </div>
            </motion.div>
          </div>
        </section>
      </main>

      <style>{`
        html { scroll-behavior: smooth; }
        ::selection { background: rgba(34,211,238,.35); color: white; }
      `}</style>
    </div>
  );
}

export default AnimatedCodeWithMeSample;



























// import React, { useEffect, useMemo, useRef, useState } from "react";
// import { motion, useMotionValue, useSpring, useTransform } from "framer-motion";
// import { ArrowRight, Cpu, Sparkles, Zap, Layers, TerminalSquare, Orbit } from "lucide-react";

// const codeSnippets = [
//   "const idea = await imagination();",
//   "animation.loop({ depth: 'infinite' })",
//   "<motion.div className='glass'>",
//   "noise.mesh().evolve({ energy: 0.98 })",
//   "cursor.follow(tempo * 0.8);",
//   "render(scene, { mood: 'dreamy' });",
// ];

// const features = [
//   {
//     title: "Breathing Mesh",
//     text: "A living gradient field pulses behind the UI, reacting like a neural canvas.",
//     icon: Sparkles,
//   },
//   {
//     title: "Magnetic Motion",
//     text: "Buttons, cards, and orbiting chips subtly bend toward the cursor.",
//     icon: Orbit,
//   },
//   {
//     title: "Code Rain Engine",
//     text: "Floating code fragments drift in 3D space and connect into constellations.",
//     icon: TerminalSquare,
//   },
//   {
//     title: "Glass Reactor",
//     text: "Layered blur, light, and reflections make the interface feel like a futuristic panel.",
//     icon: Layers,
//   },
// ];

// function useMagnetic(ref, strength = 24) {
//   const x = useMotionValue(0);
//   const y = useMotionValue(0);
//   const springX = useSpring(x, { stiffness: 180, damping: 18 });
//   const springY = useSpring(y, { stiffness: 180, damping: 18 });

//   useEffect(() => {
//     const el = ref.current;
//     if (!el) return;

//     const handleMove = (e) => {
//       const rect = el.getBoundingClientRect();
//       const dx = e.clientX - (rect.left + rect.width / 2);
//       const dy = e.clientY - (rect.top + rect.height / 2);
//       x.set((dx / rect.width) * strength);
//       y.set((dy / rect.height) * strength);
//     };

//     const reset = () => {
//       x.set(0);
//       y.set(0);
//     };

//     el.addEventListener("mousemove", handleMove);
//     el.addEventListener("mouseleave", reset);
//     return () => {
//       el.removeEventListener("mousemove", handleMove);
//       el.removeEventListener("mouseleave", reset);
//     };
//   }, [ref, strength, x, y]);

//   return { x: springX, y: springY };
// }

// function MagneticCard({ children, className = "", strength = 18 }) {
//   const ref = useRef(null);
//   const { x, y } = useMagnetic(ref, strength);
//   return (
//     <motion.div
//       ref={ref}
//       style={{ x, y }}
//       className={`will-change-transform ${className}`}
//     >
//       {children}
//     </motion.div>
//   );
// }

// function CodeOrbital() {
//   const snippets = useMemo(() => codeSnippets, []);
//   const [active, setActive] = useState(0);

//   useEffect(() => {
//     const id = setInterval(() => setActive((v) => (v + 1) % snippets.length), 1400);
//     return () => clearInterval(id);
//   }, [snippets.length]);

//   return (
//     <div className="relative mx-auto flex h-72 w-72 items-center justify-center md:h-96 md:w-96">
//       <motion.div
//         className="absolute h-44 w-44 rounded-full bg-white/10 blur-2xl"
//         animate={{ scale: [1, 1.12, 1], opacity: [0.45, 0.72, 0.45] }}
//         transition={{ duration: 4, repeat: Infinity, ease: "easeInOut" }}
//       />
//       <motion.div
//         className="absolute h-60 w-60 rounded-full border border-white/10"
//         animate={{ rotate: 360 }}
//         transition={{ duration: 18, repeat: Infinity, ease: "linear" }}
//       >
//         {[...Array(8)].map((_, i) => (
//           <motion.span
//             key={i}
//             className="absolute left-1/2 top-0 h-3 w-3 -translate-x-1/2 rounded-full bg-cyan-300 shadow-[0_0_20px_rgba(103,232,249,0.9)]"
//             style={{ transformOrigin: "50% 120px" }}
//             animate={{
//               scale: [1, 1.8, 1],
//               opacity: [0.4, 1, 0.4],
//             }}
//             transition={{
//               duration: 2.4,
//               repeat: Infinity,
//               delay: i * 0.18,
//               ease: "easeInOut",
//             }}
//           />
//         ))}
//       </motion.div>

//       <motion.div
//         key={active}
//         initial={{ opacity: 0, y: 10, filter: "blur(8px)" }}
//         animate={{ opacity: 1, y: 0, filter: "blur(0px)" }}
//         transition={{ duration: 0.45 }}
//         className="relative z-10 rounded-3xl border border-white/15 bg-slate-950/55 px-5 py-4 text-center shadow-2xl backdrop-blur-xl"
//       >
//         <div className="mb-2 text-xs uppercase tracking-[0.45em] text-cyan-200/80">Live fragment</div>
//         <div className="max-w-[220px] font-mono text-sm text-white/90 md:text-base">
//           {snippets[active]}
//         </div>
//       </motion.div>
//     </div>
//   );
// }

// function AnimatedCodeWithMeSample() {
//   const heroRef = useRef(null);
//   const canvasRef = useRef(null);
//   const pointerX = useMotionValue(0);
//   const pointerY = useMotionValue(0);
//   const rotateX = useTransform(pointerY, [-250, 250], [12, -12]);
//   const rotateY = useTransform(pointerX, [-250, 250], [-14, 14]);

//   useEffect(() => {
//     const onMove = (e) => {
//       const x = e.clientX - window.innerWidth / 2;
//       const y = e.clientY - window.innerHeight / 2;
//       pointerX.set(x);
//       pointerY.set(y);
//     };
//     window.addEventListener("pointermove", onMove);
//     return () => window.removeEventListener("pointermove", onMove);
//   }, [pointerX, pointerY]);

//   useEffect(() => {
//     const canvas = canvasRef.current;
//     if (!canvas) return;
//     const ctx = canvas.getContext("2d");
//     let raf = 0;
//     const DPR = Math.min(window.devicePixelRatio || 1, 2);
//     let w = 0;
//     let h = 0;
//     let particles = [];

//     const resize = () => {
//       w = window.innerWidth;
//       h = window.innerHeight;
//       canvas.width = Math.floor(w * DPR);
//       canvas.height = Math.floor(h * DPR);
//       canvas.style.width = `${w}px`;
//       canvas.style.height = `${h}px`;
//       ctx.setTransform(DPR, 0, 0, DPR, 0, 0);
//       particles = Array.from({ length: Math.round((w * h) / 22000) }, () => ({
//         x: Math.random() * w,
//         y: Math.random() * h,
//         vx: (Math.random() - 0.5) * 0.35,
//         vy: (Math.random() - 0.5) * 0.35,
//         r: 0.8 + Math.random() * 1.8,
//       }));
//     };

//     const draw = () => {
//       ctx.clearRect(0, 0, w, h);

//       const grad = ctx.createRadialGradient(w * 0.25, h * 0.2, 20, w * 0.5, h * 0.5, Math.max(w, h) * 0.75);
//       grad.addColorStop(0, "rgba(34,211,238,0.15)");
//       grad.addColorStop(0.35, "rgba(168,85,247,0.12)");
//       grad.addColorStop(1, "rgba(0,0,0,0)");
//       ctx.fillStyle = grad;
//       ctx.fillRect(0, 0, w, h);

//       for (const p of particles) {
//         p.x += p.vx;
//         p.y += p.vy;
//         if (p.x < -20) p.x = w + 20;
//         if (p.x > w + 20) p.x = -20;
//         if (p.y < -20) p.y = h + 20;
//         if (p.y > h + 20) p.y = -20;
//       }

//       for (let i = 0; i < particles.length; i++) {
//         const a = particles[i];
//         for (let j = i + 1; j < particles.length; j++) {
//           const b = particles[j];
//           const dx = a.x - b.x;
//           const dy = a.y - b.y;
//           const dist = Math.hypot(dx, dy);
//           if (dist < 120) {
//             ctx.strokeStyle = `rgba(148, 163, 184, ${0.09 * (1 - dist / 120)})`;
//             ctx.lineWidth = 1;
//             ctx.beginPath();
//             ctx.moveTo(a.x, a.y);
//             ctx.lineTo(b.x, b.y);
//             ctx.stroke();
//           }
//         }
//       }

//       for (const p of particles) {
//         ctx.beginPath();
//         ctx.fillStyle = "rgba(255,255,255,0.75)";
//         ctx.arc(p.x, p.y, p.r, 0, Math.PI * 2);
//         ctx.fill();
//       }

//       raf = requestAnimationFrame(draw);
//     };

//     resize();
//     draw();
//     window.addEventListener("resize", resize);
//     return () => {
//       cancelAnimationFrame(raf);
//       window.removeEventListener("resize", resize);
//     };
//   }, []);

//   return (
//     <div className="min-h-screen overflow-hidden bg-[#050816] text-white">
//       <canvas ref={canvasRef} className="pointer-events-none fixed inset-0 z-0" />

//       <div
//         className="pointer-events-none fixed inset-0 z-[1] opacity-70"
//         style={{
//           background:
//             "radial-gradient(circle at 20% 20%, rgba(34,211,238,0.18), transparent 28%), radial-gradient(circle at 80% 25%, rgba(168,85,247,0.16), transparent 26%), radial-gradient(circle at 50% 80%, rgba(59,130,246,0.14), transparent 25%)",
//         }}
//       />

//       <main className="relative z-10 mx-auto max-w-7xl px-6 py-8 md:px-10">
//         <header className="flex items-center justify-between rounded-full border border-white/10 bg-white/5 px-5 py-3 backdrop-blur-xl">
//           <div className="flex items-center gap-3">
//             <div className="grid h-10 w-10 place-items-center rounded-2xl bg-cyan-400/15 ring-1 ring-cyan-300/20">
//               <Cpu className="h-5 w-5 text-cyan-300" />
//             </div>
//             <div>
//               <div className="text-sm font-semibold tracking-wide">Quantum Code Nebula</div>
//               <div className="text-xs text-white/55">motion lab prototype</div>
//             </div>
//           </div>

//           <div className="hidden items-center gap-4 md:flex">
//             <span className="text-sm text-white/60">Inspired by fast-paced coding tutorials</span>
//             <button className="rounded-full border border-white/15 bg-white/8 px-4 py-2 text-sm font-medium text-white/90 transition hover:bg-white/12">
//               Explore scene
//             </button>
//           </div>
//         </header>

//         <section ref={heroRef} className="grid gap-12 py-16 md:grid-cols-2 md:items-center md:py-24">
//           <div className="space-y-6">
//             <motion.div
//               initial={{ opacity: 0, y: 18 }}
//               animate={{ opacity: 1, y: 0 }}
//               transition={{ duration: 0.7 }}
//               className="inline-flex items-center gap-2 rounded-full border border-cyan-300/20 bg-cyan-300/10 px-4 py-2 text-sm text-cyan-100"
//             >
//               <Zap className="h-4 w-4" />
//               Advanced animation prototype
//             </motion.div>

//             <motion.h1
//               initial={{ opacity: 0, y: 26 }}
//               animate={{ opacity: 1, y: 0 }}
//               transition={{ duration: 0.85, delay: 0.1 }}
//               className="max-w-2xl text-5xl font-black leading-[0.95] tracking-tight md:text-7xl"
//             >
//               A website that feels like a <span className="text-cyan-300">living compiler</span>.
//             </motion.h1>

//             <motion.p
//               initial={{ opacity: 0, y: 16 }}
//               animate={{ opacity: 1, y: 0 }}
//               transition={{ duration: 0.75, delay: 0.2 }}
//               className="max-w-xl text-base leading-7 text-white/70 md:text-lg"
//             >
//               This is a cinematic, unexpected motion experiment: a breathing mesh, orbital code fragments,
//               magnetic interactions, and glass panels that behave like a futuristic control room.
//             </motion.p>

//             <motion.div
//               initial={{ opacity: 0, y: 16 }}
//               animate={{ opacity: 1, y: 0 }}
//               transition={{ duration: 0.75, delay: 0.3 }}
//               className="flex flex-wrap gap-4"
//             >
//               <MagneticCard className="rounded-full" strength={22}>
//                 <button className="group inline-flex items-center gap-2 rounded-full bg-white px-5 py-3 text-sm font-semibold text-slate-950 shadow-[0_0_40px_rgba(255,255,255,0.12)] transition">
//                   Launch sequence
//                   <ArrowRight className="h-4 w-4 transition group-hover:translate-x-0.5" />
//                 </button>
//               </MagneticCard>

//               <MagneticCard className="rounded-full" strength={16}>
//                 <button className="inline-flex items-center gap-2 rounded-full border border-white/15 bg-white/7 px-5 py-3 text-sm font-semibold text-white/90 backdrop-blur-xl transition hover:bg-white/12">
//                   View motion map
//                 </button>
//               </MagneticCard>
//             </motion.div>
//           </div>

//           <motion.div
//             style={{ rotateX, rotateY, transformStyle: "preserve-3d" }}
//             className="relative mx-auto w-full max-w-xl"
//           >
//             <div className="absolute inset-0 rounded-[2rem] bg-gradient-to-br from-cyan-400/25 via-transparent to-fuchsia-500/20 blur-3xl" />
//             <div className="relative rounded-[2rem] border border-white/10 bg-white/6 p-5 shadow-2xl backdrop-blur-2xl md:p-6">
//               <div className="mb-5 flex items-center justify-between text-xs text-white/55">
//                 <span>Motion engine: active</span>
//                 <span>48fps dream state</span>
//               </div>

//               <div className="grid gap-4 md:grid-cols-[1.1fr_0.9fr]">
//                 <div className="rounded-[1.7rem] border border-white/10 bg-slate-950/55 p-5">
//                   <div className="mb-6 flex items-center gap-2 text-sm text-cyan-100">
//                     <TerminalSquare className="h-4 w-4" />
//                     Orbital terminal
//                   </div>
//                   <CodeOrbital />
//                 </div>

//                 <div className="flex flex-col gap-4">
//                   <motion.div
//                     className="rounded-[1.7rem] border border-white/10 bg-slate-950/55 p-5"
//                     animate={{ y: [0, -6, 0] }}
//                     transition={{ duration: 5, repeat: Infinity, ease: "easeInOut" }}
//                   >
//                     <div className="mb-2 text-xs uppercase tracking-[0.35em] text-white/45">Signal</div>
//                     <div className="text-3xl font-black">∞</div>
//                     <div className="mt-2 text-sm text-white/65">Interlocks with every pointer move.</div>
//                   </motion.div>

//                   <motion.div
//                     className="rounded-[1.7rem] border border-white/10 bg-gradient-to-br from-cyan-400/10 to-fuchsia-500/10 p-5"
//                     animate={{ rotate: [0, 1.5, 0] }}
//                     transition={{ duration: 7, repeat: Infinity, ease: "easeInOut" }}
//                   >
//                     <div className="mb-2 text-xs uppercase tracking-[0.35em] text-white/45">Status</div>
//                     <div className="text-lg font-semibold">Unexpected visuals online</div>
//                     <div className="mt-2 text-sm text-white/65">No stock layout. No generic hero. Just motion.</div>
//                   </motion.div>
//                 </div>
//               </div>
//             </div>
//           </motion.div>
//         </section>

//         <section className="pb-12 md:pb-20">
//           <div className="mb-6 flex items-end justify-between gap-4">
//             <div>
//               <div className="text-sm uppercase tracking-[0.35em] text-white/40">Experience layers</div>
//               <h2 className="mt-2 text-3xl font-bold md:text-4xl">Every section animates differently.</h2>
//             </div>
//             <div className="hidden text-sm text-white/55 md:block">Hover the panels to feel the pull.</div>
//           </div>

//           <div className="grid gap-5 md:grid-cols-2 xl:grid-cols-4">
//             {features.map((item, i) => {
//               const Icon = item.icon;
//               return (
//                 <MagneticCard key={item.title} className="h-full" strength={12 + i * 2}>
//                   <motion.article
//                     whileHover={{ y: -8, scale: 1.01 }}
//                     className="group h-full rounded-[1.8rem] border border-white/10 bg-white/6 p-5 shadow-lg backdrop-blur-xl"
//                   >
//                     <div className="mb-4 flex h-12 w-12 items-center justify-center rounded-2xl bg-white/8 ring-1 ring-white/10">
//                       <Icon className="h-5 w-5 text-cyan-200" />
//                     </div>
//                     <h3 className="text-xl font-semibold">{item.title}</h3>
//                     <p className="mt-3 text-sm leading-6 text-white/65">{item.text}</p>
//                     <motion.div
//                       className="mt-6 h-px w-full bg-gradient-to-r from-transparent via-cyan-200/50 to-transparent"
//                       initial={{ scaleX: 0.15, opacity: 0.2 }}
//                       whileHover={{ scaleX: 1, opacity: 1 }}
//                       transition={{ duration: 0.5 }}
//                     />
//                   </motion.article>
//                 </MagneticCard>
//               );
//             })}
//           </div>
//         </section>

//         <section className="grid gap-6 pb-20 lg:grid-cols-[1.2fr_0.8fr]">
//           <motion.div
//             initial={{ opacity: 0, y: 20 }}
//             whileInView={{ opacity: 1, y: 0 }}
//             viewport={{ once: true, amount: 0.3 }}
//             transition={{ duration: 0.7 }}
//             className="rounded-[2rem] border border-white/10 bg-white/6 p-6 backdrop-blur-xl md:p-8"
//           >
//             <div className="text-sm uppercase tracking-[0.35em] text-white/40">Build sequence</div>
//             <div className="mt-3 text-3xl font-bold">A three-stage visual story.</div>
//             <div className="mt-8 grid gap-4">
//               {[
//                 ["01", "Signal", "Particles map the space and establish rhythm."],
//                 ["02", "Orbit", "Cards and text drift with magnetic, physical motion."],
//                 ["03", "Emerge", "A cinematic interface resolves into a bold CTA."],
//               ].map(([n, title, text]) => (
//                 <motion.div
//                   key={n}
//                   whileHover={{ x: 8 }}
//                   className="flex items-start gap-4 rounded-[1.4rem] border border-white/8 bg-slate-950/35 p-4"
//                 >
//                   <div className="grid h-12 w-12 shrink-0 place-items-center rounded-2xl bg-white/8 text-sm font-bold text-cyan-200">
//                     {n}
//                   </div>
//                   <div>
//                     <div className="text-lg font-semibold">{title}</div>
//                     <div className="mt-1 text-sm leading-6 text-white/65">{text}</div>
//                   </div>
//                 </motion.div>
//               ))}
//             </div>
//           </motion.div>

//           <motion.div
//             initial={{ opacity: 0, y: 20 }}
//             whileInView={{ opacity: 1, y: 0 }}
//             viewport={{ once: true, amount: 0.3 }}
//             transition={{ duration: 0.75, delay: 0.1 }}
//             className="rounded-[2rem] border border-white/10 bg-gradient-to-br from-cyan-400/12 via-white/6 to-fuchsia-500/12 p-6 backdrop-blur-xl md:p-8"
//           >
//             <div className="text-sm uppercase tracking-[0.35em] text-white/40">Live atmosphere</div>
//             <div className="mt-3 text-3xl font-bold">A stage that never stays still.</div>
//             <p className="mt-4 text-sm leading-6 text-white/65">
//               The whole composition is built to feel like a premium coding intro sequence, but with a more
//               surreal science-lab mood than a standard tutorial landing page.
//             </p>
//             <div className="mt-6 grid gap-3">
//               {[
//                 "Adaptive glow reacts to screen size",
//                 "Orbital motion changes with pointer movement",
//                 "Background particles connect into constellations",
//                 "Glass surfaces create depth without clutter",
//               ].map((t) => (
//                 <div key={t} className="flex items-center gap-3 rounded-2xl border border-white/8 bg-slate-950/35 px-4 py-3 text-sm text-white/75">
//                   <span className="h-2.5 w-2.5 rounded-full bg-cyan-300 shadow-[0_0_16px_rgba(103,232,249,0.9)]" />
//                   {t}
//                 </div>
//               ))}
//             </div>
//           </motion.div>
//         </section>
//       </main>

//       <style>{`
//         html { scroll-behavior: smooth; }
//         ::selection { background: rgba(34,211,238,.35); color: white; }
//       `}</style>
//     </div>
//   );
// }

// export default AnimatedCodeWithMeSample;












































// import React, { useEffect, useMemo, useState } from "react";
// import { motion, useMotionValue, useSpring, useTransform } from "framer-motion";
// import {
//   ArrowRight,
//   Code2,
//   Github,
//   Layers3,
//   Play,
//   Sparkles,
//   Zap,
// } from "lucide-react";

// const projects = [
//   {
//     title: "Neon Portfolio",
//     tag: "HTML • CSS • JS",
//     desc: "A cinematic landing page with layered gradients, floating cards, and crisp micro-interactions.",
//   },
//   {
//     title: "Motion Dashboard",
//     tag: "React • Framer Motion",
//     desc: "A polished UI with scroll reveals, elastic hover states, and animated metric tiles.",
//   },
//   {
//     title: "3D Product Hero",
//     tag: "Premium UI concept",
//     desc: "A depth-driven hero section that feels alive with glow, drift, and subtle parallax.",
//   },
// ];

// const features = [
//   {
//     icon: Sparkles,
//     title: "Cinematic motion",
//     desc: "Soft spring physics, reveal sequencing, and gentle drift make the page feel crafted.",
//   },
//   {
//     icon: Layers3,
//     title: "Layered depth",
//     desc: "Glass panels, blurred orbs, and floating surfaces create a premium feel without clutter.",
//   },
//   {
//     icon: Zap,
//     title: "Easy to customize",
//     desc: "All content is data-driven, so you can swap text, cards, and colors in minutes.",
//   },
// ];

// function usePointerGlow() {
//   const x = useMotionValue(0);
//   const y = useMotionValue(0);
//   const springX = useSpring(x, { stiffness: 120, damping: 20, mass: 0.3 });
//   const springY = useSpring(y, { stiffness: 120, damping: 20, mass: 0.3 });

//   useEffect(() => {
//     const move = (e) => {
//       x.set(e.clientX);
//       y.set(e.clientY);
//     };
//     window.addEventListener("pointermove", move);
//     return () => window.removeEventListener("pointermove", move);
//   }, [x, y]);

//   return { springX, springY };
// }

// function Card({ children, className = "", delay = 0 }) {
//   return (
//     <motion.div
//       initial={{ opacity: 0, y: 24, scale: 0.97 }}
//       whileInView={{ opacity: 1, y: 0, scale: 1 }}
//       viewport={{ once: true, amount: 0.18 }}
//       transition={{ duration: 0.7, delay, ease: [0.16, 1, 0.3, 1] }}
//       className={className}
//     >
//       {children}
//     </motion.div>
//   );
// }

// function CodeWindow() {
//   const lines = [
//     "const launch = () => {",
//     "  setTheme('neon');",
//     "  setMotion('smooth');",
//     "  return build('wow');",
//     "};",
//   ];

//   return (
//     <motion.div
//       initial={{ opacity: 0, x: 24, rotate: 3 }}
//       animate={{ opacity: 1, x: 0, rotate: 0 }}
//       transition={{ duration: 0.8, ease: [0.16, 1, 0.3, 1] }}
//       className="relative w-full max-w-xl overflow-hidden rounded-[28px] border border-white/15 bg-white/8 shadow-2xl backdrop-blur-xl"
//     >
//       <div className="flex items-center gap-2 border-b border-white/10 px-5 py-4">
//         <span className="h-3 w-3 rounded-full bg-red-400/90" />
//         <span className="h-3 w-3 rounded-full bg-yellow-400/90" />
//         <span className="h-3 w-3 rounded-full bg-green-400/90" />
//         <div className="ml-3 text-sm text-white/60">Animated.jsx</div>
//       </div>
//       <div className="grid gap-3 p-6 sm:p-7">
//         {lines.map((line, idx) => (
//           <motion.div
//             key={line}
//             initial={{ opacity: 0, x: -12 }}
//             animate={{ opacity: 1, x: 0 }}
//             transition={{ delay: 0.25 + idx * 0.12, duration: 0.45 }}
//             className="font-mono text-sm text-cyan-100/90 sm:text-[15px]"
//           >
//             <span className="text-cyan-300">{String(idx + 1).padStart(2, "0")}</span>
//             <span className="mx-3 text-white/30">|</span>
//             {line}
//           </motion.div>
//         ))}
//         <motion.div
//           animate={{ opacity: [0.35, 1, 0.35] }}
//           transition={{ duration: 1.6, repeat: Infinity }}
//           className="mt-2 h-4 w-2 rounded-full bg-cyan-300"
//         />
//       </div>
//     </motion.div>
//   );
// }

// export default function AnimatedCodeWithMeSample() {
//   const { springX, springY } = usePointerGlow();
//   const [scrollYProgress, setScrollYProgress] = useState(0);
//   const navItems = useMemo(() => ["Home", "Projects", "Motion", "Contact"], []);

//   useEffect(() => {
//     const onScroll = () => {
//       const h = document.documentElement.scrollHeight - window.innerHeight;
//       setScrollYProgress(h > 0 ? window.scrollY / h : 0);
//     };
//     window.addEventListener("scroll", onScroll, { passive: true });
//     onScroll();
//     return () => window.removeEventListener("scroll", onScroll);
//   }, []);

//   const glowX = useTransform(springX, (v) => v - 220);
//   const glowY = useTransform(springY, (v) => v - 220);

//   return (
//     <div className="relative min-h-screen overflow-hidden bg-[#060816] text-white">
//       <motion.div
//         className="pointer-events-none fixed inset-0 z-0 opacity-60"
//         style={{ x: glowX, y: glowY }}
//       >
//         <div className="h-[440px] w-[440px] rounded-full bg-cyan-500/20 blur-3xl" />
//       </motion.div>

//       <div className="pointer-events-none fixed inset-0 z-0 bg-[radial-gradient(circle_at_top,rgba(64,224,255,0.14),transparent_32%),radial-gradient(circle_at_bottom_right,rgba(168,85,247,0.16),transparent_28%)]" />
//       <div className="pointer-events-none fixed inset-0 z-0 bg-[linear-gradient(to_bottom,rgba(255,255,255,0.05)_1px,transparent_1px),linear-gradient(to_right,rgba(255,255,255,0.05)_1px,transparent_1px)] bg-[size:72px_72px] opacity-[0.10]" />

//       <div className="fixed left-0 top-0 z-50 h-1 w-full bg-white/10">
//         <motion.div
//           className="h-full origin-left bg-gradient-to-r from-cyan-400 via-fuchsia-500 to-violet-400"
//           style={{ scaleX: scrollYProgress }}
//         />
//       </div>

//       <header className="relative z-10 mx-auto flex max-w-7xl items-center justify-between px-5 py-5 sm:px-8 lg:px-10">
//         <div className="flex items-center gap-3">
//           <div className="grid h-11 w-11 place-items-center rounded-2xl border border-white/10 bg-white/8 shadow-lg shadow-cyan-500/10 backdrop-blur">
//             <Code2 className="h-5 w-5 text-cyan-300" />
//           </div>
//           <div>
//             <div className="text-sm font-semibold tracking-[0.25em] text-white/80">CODE WITH ME</div>
//             <div className="text-xs text-white/45">Animated website sample</div>
//           </div>
//         </div>

//         <nav className="hidden items-center gap-7 rounded-full border border-white/10 bg-white/6 px-5 py-3 backdrop-blur-md md:flex">
//           {navItems.map((item) => (
//             <a key={item} href="#" className="text-sm text-white/70 transition hover:text-white">
//               {item}
//             </a>
//           ))}
//         </nav>

//         <button className="inline-flex items-center gap-2 rounded-full border border-cyan-400/30 bg-cyan-400/10 px-4 py-2 text-sm font-medium text-cyan-100 shadow-lg shadow-cyan-500/10 transition hover:-translate-y-0.5 hover:bg-cyan-400/15">
//           Watch demo <Play className="h-4 w-4" />
//         </button>
//       </header>

//       <main className="relative z-10 mx-auto max-w-7xl px-5 pb-20 pt-8 sm:px-8 lg:px-10 lg:pb-28 lg:pt-14">
//         <section className="grid items-center gap-14 lg:grid-cols-2 lg:gap-10">
//           <div>
//             <motion.div
//               initial={{ opacity: 0, y: 18 }}
//               animate={{ opacity: 1, y: 0 }}
//               transition={{ duration: 0.65 }}
//               className="mb-6 inline-flex items-center gap-2 rounded-full border border-white/10 bg-white/6 px-4 py-2 text-sm text-white/70 backdrop-blur"
//             >
//               <Sparkles className="h-4 w-4 text-cyan-300" />
//               Premium motion-inspired landing page
//             </motion.div>

//             <motion.h1
//               initial={{ opacity: 0, y: 22 }}
//               animate={{ opacity: 1, y: 0 }}
//               transition={{ duration: 0.75, delay: 0.05 }}
//               className="max-w-2xl text-5xl font-black leading-[1.02] tracking-tight sm:text-6xl lg:text-7xl"
//             >
//               Build a website that feels
//               <span className="bg-gradient-to-r from-cyan-300 via-fuchsia-400 to-violet-300 bg-clip-text text-transparent">
//                 alive
//               </span>
//             </motion.h1>

//             <motion.p
//               initial={{ opacity: 0, y: 18 }}
//               animate={{ opacity: 1, y: 0 }}
//               transition={{ duration: 0.75, delay: 0.12 }}
//               className="mt-6 max-w-xl text-base leading-7 text-white/68 sm:text-lg"
//             >
//               This sample blends the kind of modern animated web content seen in coding channels:
//               glass UI, motion-rich hero sections, floating cards, and polished portfolio-style storytelling.
//             </motion.p>

//             <motion.div
//               initial={{ opacity: 0, y: 18 }}
//               animate={{ opacity: 1, y: 0 }}
//               transition={{ duration: 0.75, delay: 0.18 }}
//               className="mt-8 flex flex-wrap gap-4"
//             >
//               <a
//                 href="#projects"
//                 className="inline-flex items-center gap-2 rounded-full bg-white px-6 py-3 text-sm font-semibold text-slate-950 transition hover:-translate-y-0.5"
//               >
//                 Explore sections <ArrowRight className="h-4 w-4" />
//               </a>
//               <a
//                 href="#features"
//                 className="inline-flex items-center gap-2 rounded-full border border-white/12 bg-white/6 px-6 py-3 text-sm font-semibold text-white/85 backdrop-blur transition hover:bg-white/10"
//               >
//                 Motion details <Github className="h-4 w-4" />
//               </a>
//             </motion.div>

//             <div className="mt-10 grid max-w-2xl grid-cols-3 gap-3 sm:gap-4">
//               {[
//                 ["120+", "micro-interactions"],
//                 ["3 layers", "depth system"],
//                 ["60fps", "smooth feel"],
//               ].map(([value, label]) => (
//                 <Card key={value} className="rounded-[22px] border border-white/10 bg-white/6 p-4 backdrop-blur-md">
//                   <div className="text-2xl font-bold sm:text-3xl">{value}</div>
//                   <div className="mt-1 text-xs uppercase tracking-[0.24em] text-white/48">{label}</div>
//                 </Card>
//               ))}
//             </div>
//           </div>

//           <div className="relative flex justify-center lg:justify-end">
//             <div className="absolute -left-6 top-8 h-28 w-28 rounded-full bg-cyan-400/20 blur-3xl" />
//             <div className="absolute -right-8 bottom-10 h-36 w-36 rounded-full bg-fuchsia-500/20 blur-3xl" />
//             <CodeWindow />
//           </div>
//         </section>

//         <section id="features" className="mt-20 grid gap-5 md:grid-cols-3">
//           {features.map((feature, index) => {
//             const Icon = feature.icon;
//             return (
//               <Card key={feature.title} delay={index * 0.08} className="rounded-[26px] border border-white/10 bg-white/6 p-6 shadow-2xl shadow-black/20 backdrop-blur-md transition hover:-translate-y-1 hover:bg-white/8">
//                 <div className="flex h-12 w-12 items-center justify-center rounded-2xl border border-white/10 bg-white/8">
//                   <Icon className="h-5 w-5 text-cyan-300" />
//                 </div>
//                 <h3 className="mt-5 text-xl font-semibold">{feature.title}</h3>
//                 <p className="mt-3 text-sm leading-6 text-white/65">{feature.desc}</p>
//               </Card>
//             );
//           })}
//         </section>

//         <section id="projects" className="mt-20">
//           <div className="mb-8 flex items-end justify-between gap-6">
//             <div>
//               <div className="text-sm uppercase tracking-[0.28em] text-white/45">Featured sections</div>
//               <h2 className="mt-3 text-3xl font-bold sm:text-4xl">A sample layout inspired by modern coding-content thumbnails</h2>
//             </div>
//             <div className="hidden text-sm text-white/55 md:block">Hover-ready cards, glowing accents, and clean spacing</div>
//           </div>

//           <div className="grid gap-5 lg:grid-cols-3">
//             {projects.map((project, index) => (
//               <Card key={project.title} delay={index * 0.08} className="group rounded-[28px] border border-white/10 bg-gradient-to-b from-white/8 to-white/4 p-6 shadow-2xl shadow-black/20 backdrop-blur-md transition hover:-translate-y-1 hover:border-cyan-400/25">
//                 <div className="mb-5 flex items-center justify-between">
//                   <div className="rounded-full border border-cyan-400/20 bg-cyan-400/10 px-3 py-1 text-xs font-medium text-cyan-100">
//                     {project.tag}
//                   </div>
//                   <div className="h-10 w-10 rounded-full border border-white/10 bg-white/6 transition group-hover:rotate-12" />
//                 </div>
//                 <h3 className="text-2xl font-semibold">{project.title}</h3>
//                 <p className="mt-3 text-sm leading-6 text-white/65">{project.desc}</p>
//                 <div className="mt-6 h-px w-full bg-white/10" />
//                 <button className="mt-5 inline-flex items-center gap-2 text-sm font-semibold text-cyan-200 transition group-hover:translate-x-1">
//                   View animation <ArrowRight className="h-4 w-4" />
//                 </button>
//               </Card>
//             ))}
//           </div>
//         </section>

//         <section className="mt-20 grid gap-6 lg:grid-cols-[1.1fr_0.9fr]">
//           <Card className="rounded-[30px] border border-white/10 bg-white/6 p-7 shadow-2xl shadow-black/20 backdrop-blur-md">
//             <div className="flex flex-wrap items-center gap-3">
//               <div className="rounded-full border border-white/10 bg-white/8 px-3 py-1 text-xs uppercase tracking-[0.28em] text-white/50">
//                 Motion recipe
//               </div>
//               <div className="text-sm text-white/55">Designed for landing pages, portfolios, and demo reels</div>
//             </div>
//             <ul className="mt-6 space-y-4 text-sm leading-7 text-white/68">
//               <li>• Smooth reveal animations as sections enter the viewport.</li>
//               <li>• Pointer-follow glow for a premium interactive feel.</li>
//               <li>• Sticky progress bar to make scrolling feel dynamic.</li>
//               <li>• Glassmorphism panels and neon gradients for a modern look.</li>
//             </ul>
//           </Card>

//           <Card className="rounded-[30px] border border-white/10 bg-gradient-to-br from-cyan-400/15 to-fuchsia-500/10 p-7 shadow-2xl shadow-black/20 backdrop-blur-md">
//             <div className="text-sm uppercase tracking-[0.28em] text-white/50">Next step</div>
//             <h3 className="mt-3 text-3xl font-bold">Turn this into a full portfolio or product page.</h3>
//             <p className="mt-4 text-sm leading-7 text-white/65">
//               Replace the placeholder copy with your own service sections, add real project screenshots, and connect the buttons to routes or WhatsApp.
//             </p>
//             <button className="mt-6 inline-flex items-center gap-2 rounded-full bg-white px-6 py-3 text-sm font-semibold text-slate-950 transition hover:-translate-y-0.5">
//               Use this layout <ArrowRight className="h-4 w-4" />
//             </button>
//           </Card>
//         </section>
//       </main>

//       <footer className="relative z-10 border-t border-white/10 px-5 py-8 text-center text-sm text-white/45 sm:px-8 lg:px-10">
//         Built as an inspired sample for an animated coding-style website.
//       </footer>
//     </div>
//   );
// }
