import { Component, Suspense, useMemo, useRef, useState } from 'react'
import { Canvas, useFrame } from '@react-three/fiber'
import { Html, OrbitControls } from '@react-three/drei'
import * as THREE from 'three'
import { Activity, RotateCcw } from 'lucide-react'
import { deviceName, levelOf } from '../../utils/format.js'
import './network-topology-3d.css'

const COLORS = { normal: '#4ade80', blue: '#93c5fd', anomaly: '#f97316', text: '#f3f4f6', metal: '#39424c', edge: '#bdc6d1' }
const DEVICE_LIST = [
  { id: 'router', name: 'Router-2911', type: 'Router', position: [-3.25, 1.05, 0] },
  { id: 'switch', name: 'Switch-2960', type: 'Switch', position: [0, -0.1, 0] },
  { id: 'target', name: 'Target: Router-2911', type: 'Target', position: [3.1, 1.2, 0] },
  { id: 'pc0', name: 'PC0', type: 'Workstation', position: [-3.0, -1.9, 0] },
  { id: 'pc1', name: 'PC1', type: 'Workstation', position: [-0.9, -2.35, 0] },
  { id: 'server', name: 'Server0', type: 'Server', position: [3.0, -1.75, 0] },
]

function nodeTone(node, incidents, logs) {
  if (!node) return 'normal'
  const term = node.id === 'target' ? 'router-2911' : node.name.toLowerCase()
  const records = [...incidents, ...logs].filter((r) => deviceName(r).toLowerCase().includes(term))
  if (records.some((r) => levelOf(r.severity || r.level) === 'CRITICAL')) return 'critical'
  if (records.some((r) => levelOf(r.severity || r.level) === 'WARNING')) return 'warning'
  return 'normal'
}

function GridDots() {
  const points = useMemo(() => {
    const coords = []
    for (let x = -7; x <= 7; x += 0.34) for (let y = -3.7; y <= 3.7; y += 0.34) coords.push(x, y, -1.15)
    const geometry = new THREE.BufferGeometry()
    geometry.setAttribute('position', new THREE.Float32BufferAttribute(coords, 3))
    return geometry
  }, [])
  return <points geometry={points}><pointsMaterial color="#293441" size={0.018} sizeAttenuation transparent opacity={0.68} depthWrite={false}/></points>
}

function StatusLight({ color, position }) {
  return <mesh position={position}><sphereGeometry args={[0.045, 12, 12]}/><meshStandardMaterial color={color} emissive={color} emissiveIntensity={1.6}/></mesh>
}

function RouterModel({ tone }) {
  const status = tone === 'warning' || tone === 'critical' ? COLORS.anomaly : COLORS.normal
  return <group>
    <mesh position={[0, -0.12, 0]}><cylinderGeometry args={[0.78, 0.86, 0.24, 48]}/><meshStandardMaterial color="#11161d" metalness={0.72} roughness={0.28}/></mesh>
    <mesh position={[0, 0.02, 0]}><cylinderGeometry args={[0.78, 0.78, 0.06, 48]}/><meshStandardMaterial color="#687482" metalness={0.72} roughness={0.27}/></mesh>
    <mesh position={[0, 0.105, 0]}><cylinderGeometry args={[0.75, 0.75, 0.13, 48]}/><meshStandardMaterial color="#35414d" metalness={0.52} roughness={0.31}/></mesh>
    <mesh position={[0, 0.18, 0]}><cylinderGeometry args={[0.75, 0.75, 0.035, 48]}/><meshStandardMaterial color="#1b242d" metalness={0.38} roughness={0.36}/></mesh>
    {[[-0.24,0.2,0],[0.24,0.2,0],[0,0.2,-0.24],[0,0.2,0.24]].map((p,i)=><mesh key={i} position={p} rotation={[0,Math.PI/4,0]}><boxGeometry args={[0.48,0.025,0.045]}/><meshStandardMaterial color="#dbe6f0" metalness={0.55}/></mesh>)}
    <StatusLight color={status} position={[0.64,0.08,0.35]}/>
    <mesh position={[0, -0.22, 0]}><torusGeometry args={[0.8,0.018,6,56]}/><meshBasicMaterial color="#b8c9db"/></mesh>
  </group>
}

function SwitchModel() {
  return <group>
    <mesh position={[0,0,0]}><boxGeometry args={[1.25,0.38,0.92]}/><meshStandardMaterial color="#26323d" metalness={0.66} roughness={0.29}/></mesh>
    <mesh position={[0,0.21,0]} rotation={[0,0,0]}><boxGeometry args={[1.24,0.035,0.91]}/><meshStandardMaterial color="#526170" metalness={0.62}/></mesh>
    <mesh position={[0,-0.205,0]}><boxGeometry args={[1.25,0.035,0.92]}/><meshStandardMaterial color="#10161c" metalness={0.55}/></mesh>
    {[[-.24,.24,0],[.24,.24,0],[0,.24,-.24],[0,.24,.24]].map((p,i)=><mesh key={i} position={p} rotation={[0,Math.PI/4,0]}><boxGeometry args={[.28,.018,.035]}/><meshStandardMaterial color="#e1e9f0"/></mesh>)}
    {[-.42,-.21,0,.21,.42].map((x,i)=><mesh key={i} position={[x,-.01,.475]}><boxGeometry args={[.11,.09,.025]}/><meshStandardMaterial color="#111820"/></mesh>)}
    <StatusLight color={COLORS.normal} position={[-.5,0,.51]}/>
  </group>
}

function ServerModel() {
  return <group>
    <mesh position={[0,0,0]}><boxGeometry args={[.76,1.25,.68]}/><meshStandardMaterial color="#27323d" metalness={.68} roughness={.32}/></mesh>
    <mesh position={[0,0,.35]}><boxGeometry args={[.67,1.15,.025]}/><meshStandardMaterial color="#111820" metalness={.36}/></mesh>
    {[-.42,-.14,.14,.42].map((y,i)=><group key={i}><mesh position={[0,y,.376]}><boxGeometry args={[.52,.19,.015]}/><meshStandardMaterial color="#202a34"/></mesh><mesh position={[0,y+.04,.388]}><boxGeometry args={[.37,.015,.008]}/><meshStandardMaterial color="#667585"/></mesh><StatusLight color={i===0?COLORS.blue:COLORS.normal} position={[.22,y-.045,.4]}/></group>)}
    <mesh position={[0,-.64,0]}><boxGeometry args={[.86,.06,.73]}/><meshStandardMaterial color="#161d25" metalness={.7}/></mesh>
  </group>
}

function WorkstationModel() {
  return <group>
    <mesh position={[0,.36,-.08]}><boxGeometry args={[.82,.56,.1]}/><meshStandardMaterial color="#aab6c4" metalness={.7} roughness={.28}/></mesh>
    <mesh position={[0,.37,-.015]}><boxGeometry args={[.74,.45,.02]}/><meshStandardMaterial color="#101b27" emissive="#163248" emissiveIntensity={.28}/></mesh>
    <mesh position={[0,.02,-.08]}><boxGeometry args={[.1,.16,.1]}/><meshStandardMaterial color="#7d8b99" metalness={.65}/></mesh>
    <mesh position={[0,-.08,.0]}><boxGeometry args={[.34,.045,.3]}/><meshStandardMaterial color="#95a3b1" metalness={.66}/></mesh>
    <mesh position={[.52,-.12,.05]}><boxGeometry args={[.25,.72,.42]}/><meshStandardMaterial color="#394653" metalness={.62} roughness={.32}/></mesh>
    <mesh position={[.52,-.12,.265]}><boxGeometry args={[.18,.63,.018]}/><meshStandardMaterial color="#121920"/></mesh>
    <StatusLight color={COLORS.blue} position={[.52,-.33,.28]}/>
  </group>
}

function Device({ node, selected, onSelect, incidents, logs }) {
  const [hovered, setHovered] = useState(false)
  const tone = nodeTone(node, incidents, logs)
  const anomaly = tone === 'warning' || tone === 'critical'
  const color = anomaly ? COLORS.anomaly : COLORS.normal
  return <group position={node.position} onClick={(e)=>{e.stopPropagation();onSelect(node.id)}} onPointerOver={(e)=>{e.stopPropagation();setHovered(true);document.body.style.cursor='pointer'}} onPointerOut={()=>{setHovered(false);document.body.style.cursor='auto'}} scale={hovered||selected?.id===node.id?1.08:1}>
    {node.id==='router'?<RouterModel tone={tone}/>:node.id==='switch'?<SwitchModel/>:node.id==='server'?<ServerModel/>:node.id==='target'?<group><ServerModel/><mesh position={[0,.72,0]}><cylinderGeometry args={[.3,.3,.13,28]}/><meshStandardMaterial color="#526273" metalness={.72}/></mesh><mesh position={[0,.82,0]}><cylinderGeometry args={[.3,.3,.045,28]}/><meshStandardMaterial color="#263443"/></mesh></group>:<WorkstationModel/>}
    {selected?.id===node.id&&<mesh position={[0,-.05,0]} rotation={[-Math.PI/2,0,0]}><ringGeometry args={[.9,1,.64]}/><meshBasicMaterial color={anomaly?COLORS.anomaly:COLORS.blue} transparent opacity={.62} side={THREE.DoubleSide}/></mesh>}
    <Html position={[0,node.id==='server'?-.82:node.id.startsWith('pc')?-.48:node.id==='switch'?.72:node.id==='target'?1.15:.8,0]} center distanceFactor={9} occlude={false} className="topology-label-html"><button className={`topology-label ${selected?.id===node.id?'selected':''}`} onClick={(e)=>{e.stopPropagation();onSelect(node.id)}}>{node.name}</button></Html>
  </group>
}

const LINKS = [['router','switch',true],['switch','target',false],['switch','pc0',false],['switch','pc1',false],['switch','server',false]]
function LinkPath({ a, b, anomaly, selected, onSelect }) {
  const packet = useRef()
  const reducedMotion = useMemo(() => window.matchMedia?.('(prefers-reduced-motion: reduce)').matches ?? false, [])
  const start = new THREE.Vector3(...a.position); start.z = 0
  const end = new THREE.Vector3(...b.position); end.z = 0
  const curve = useMemo(()=>new THREE.CatmullRomCurve3([start,new THREE.Vector3((start.x+end.x)/2,(start.y+end.y)/2+0.16,0),end]),[a.id,b.id])
  const tube = useMemo(()=>new THREE.TubeGeometry(curve,48,.018,7,false),[curve])
  useFrame(({clock})=>{if(!reducedMotion&&packet.current){const t=(clock.getElapsedTime()*.18)%1;packet.current.position.copy(curve.getPoint(t))}})
  const color = anomaly ? COLORS.anomaly : COLORS.blue
  return <group onClick={(e)=>{e.stopPropagation();onSelect(anomaly?'router':'switch')}}>
    <mesh geometry={tube}><meshBasicMaterial color={color} transparent opacity={(selected?.id===a.id||selected?.id===b.id) ? .78 : .48}/></mesh>
    <mesh ref={packet}><sphereGeometry args={[anomaly ? .055 : .035,12,12]}/><meshBasicMaterial color={color}/></mesh>
    {anomaly&&<><mesh position={curve.getPoint(.52)}><sphereGeometry args={[.12,18,18]}/><meshBasicMaterial color={COLORS.anomaly} transparent opacity={.16}/></mesh><mesh position={curve.getPoint(.52)}><sphereGeometry args={[.055,16,16]}/><meshStandardMaterial color={COLORS.anomaly} emissive={COLORS.anomaly} emissiveIntensity={2}/></mesh></>}
  </group>
}

function Scene({ incidents, logs, selected, setSelected }) {
  return <>
    <color attach="background" args={['#0a0b0d']}/><GridDots/>
    <ambientLight intensity={1.25}/><directionalLight position={[-4,7,8]} intensity={2.1}/><directionalLight position={[4,2,-3]} intensity={.8} color="#93c5fd"/>
    {LINKS.map(([aid,bid,anomaly])=><LinkPath key={`${aid}-${bid}`} a={DEVICE_LIST.find(n=>n.id===aid)} b={DEVICE_LIST.find(n=>n.id===bid)} anomaly={anomaly} selected={selected} onSelect={id=>setSelected(DEVICE_LIST.find(n=>n.id===id))}/>)}
    {DEVICE_LIST.map(node=><Device key={node.id} node={node} selected={selected} onSelect={id=>setSelected(DEVICE_LIST.find(n=>n.id===id))} incidents={incidents} logs={logs}/>)}
    <Html position={[-1.65,1.7,.1]} center distanceFactor={8} className="anomaly-html"><span>⚠ Anomaly zone: Gi0/0 · reference marker</span></Html>
    <OrbitControls target={[0,-.15,0]} enablePan={false} enableDamping dampingFactor={.08} minDistance={7.5} maxDistance={15} minPolarAngle={Math.PI*.28} maxPolarAngle={Math.PI*.59} minAzimuthAngle={-Math.PI*.34} maxAzimuthAngle={Math.PI*.34}/>
  </>
}

class WebGLBoundary extends Component {
  state = { failed: false }
  static getDerivedStateFromError() { return { failed: true } }
  render() { return this.state.failed ? <div className="topology-3d-fallback">Interactive 3D is unavailable in this browser. The device layout remains available in the topology view.</div> : this.props.children }
}

function SceneContent({ incidents, logs }) {
  const [selected,setSelected]=useState(DEVICE_LIST[0])
  const [resetKey,setResetKey]=useState(0)
  const tone=nodeTone(selected,incidents,logs)
  return <div className="network-3d-shell">
    <div className="network-3d-tools"><span className="reference-tag"><Activity size={13}/> Packet Tracer reference · illustrative packet animation</span><button title="Reset camera" aria-label="Reset camera" onClick={()=>setResetKey(n=>n+1)}><RotateCcw size={15}/> Reset view</button></div>
    <WebGLBoundary><Canvas key={resetKey} camera={{position:[0,0,11.8],fov:40,near:.1,far:80}} dpr={[1,1.7]} gl={{antialias:true,alpha:false}} fallback={<div className="topology-3d-fallback">WebGL is unavailable. Open this dashboard in a browser with WebGL enabled.</div>}><Suspense fallback={null}><Scene incidents={incidents} logs={logs} selected={selected} setSelected={setSelected}/></Suspense></Canvas></WebGLBoundary>
    <div className="network-3d-details"><span className={`status-orb ${tone}`}/><div><b>{selected.name}</b><small>{selected.type} · {tone==='normal'?'No matching incident/log signal':'Matching '+tone+' signal'} · IP and interface telemetry unavailable</small></div><span className="data-chip">{selected.id==='router'?'Reference marker · Gi0/0':'Reference layout'}</span></div>
  </div>
}

export default function NetworkTopology3D({ incidents=[], logs=[] }) { return <SceneContent incidents={incidents} logs={logs}/> }
