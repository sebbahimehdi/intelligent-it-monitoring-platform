import { Activity, Bell, Bot, ChartNoAxesCombined, CircleHelp, FileText, LayoutDashboard, Network, Settings as SettingsIcon, ShieldAlert, Wrench, ChevronDown, MoreHorizontal } from 'lucide-react'
import { Link, NavLink, Outlet, useLocation } from 'react-router-dom'
import { useState } from 'react'
import { usePlatform } from '../../context/PlatformContext.jsx'

const links = [
  ['Overview', '/', LayoutDashboard], ['Incidents', '/incidents', ShieldAlert], ['Logs', '/logs', FileText], ['Topology', '/topology', Network],
  ['AI Analysis', '/ai-analysis', Bot], ['Remediation', '/remediation', Wrench], ['Reports', '/reports', ChartNoAxesCombined],
]
const titles = { '/': 'Operations overview', '/incidents': 'Incidents', '/topology': 'Network topology', '/logs': 'Logs & evidence', '/ai-analysis': 'AI analysis', '/remediation': 'Remediation', '/notifications': 'Notifications', '/reports': 'Reports', '/settings': 'Settings' }

function BrandMark() { return <div className="brand-mark"><span>✦</span></div> }

export default function AppShell() {
  const { resources } = usePlatform()
  const [profileOpen, setProfileOpen] = useState(false)
  const [moreOpen, setMoreOpen] = useState(false)
  const location = useLocation()
  const health = resources.gateway.data?.status
  const notifications = resources.notifications.data?.items || []
  const unread = notifications.filter((item) => !item.read).length
  const title = location.pathname.startsWith('/incidents/') ? 'Incident details' : (titles[location.pathname] || 'INTEL-IT')

  return <div className="app-frame">
    <header className="topbar noc-topbar">
      <NavLink className="brand noc-brand" to="/"><BrandMark/><span><b>INTEL·IT <em>MONITOR</em></b><small>Intelligent IT Monitoring Platform</small></span></NavLink>
      <nav className="main-nav noc-main-nav" aria-label="Main navigation">{links.filter(([label])=>['Overview','Topology','Incidents','Remediation'].includes(label)).map(([label, path, Icon]) => <NavLink key={path} end={path === '/'} to={path} className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}><Icon size={15}/><span>{label}</span></NavLink>)}
        <div className="nav-more-wrap"><button className={`nav-link nav-more ${['/logs','/ai-analysis','/reports'].includes(location.pathname)?'active':''}`} onClick={()=>setMoreOpen(value=>!value)} aria-expanded={moreOpen}><MoreHorizontal size={16}/><span>More</span></button>{moreOpen&&<div className="nav-more-menu">{links.filter(([label])=>['Logs','AI Analysis','Reports'].includes(label)).map(([label,path,Icon])=><NavLink key={path} to={path} onClick={()=>setMoreOpen(false)}><Icon size={15}/>{label}</NavLink>)}</div>}</div>
      </nav>
      <div className={`gateway-pill noc-gateway ${resources.gateway.status === 'success' && health === 'UP' ? 'online' : resources.gateway.status === 'loading' ? 'checking' : 'offline'}`}><span className="pulse-dot"/>System {resources.gateway.status === 'success' && health === 'UP' ? 'live' : resources.gateway.status === 'loading' ? 'checking' : 'offline'}</div>
      <span className="noc-environment">NETWORK · LOCAL</span>
      <span className="header-date">{new Intl.DateTimeFormat(undefined,{month:'short',day:'2-digit',year:'numeric'}).format(new Date())}</span>
      <Link className="header-bell" to="/notifications" aria-label={`Notifications, ${unread} unread`}><Bell size={20}/>{unread>0&&<i/>}</Link>
      <div className="profile-menu"><button className="profile" onClick={()=>setProfileOpen(open=>!open)} aria-expanded={profileOpen}><div className="avatar">IT</div><span><b>Operations</b><small>Analyst</small></span><ChevronDown size={14}/></button>{profileOpen&&<div className="profile-dropdown"><Link to="/settings" onClick={()=>setProfileOpen(false)}><SettingsIcon size={15}/> Settings / System Status</Link></div>}</div>
    </header>
    <main className="main-content"><div className="mobile-title"><span className="eyebrow">INTEL-IT / CONSOLE</span><h1>{title}</h1></div><Outlet/></main>
    <footer className="footer"><span><Activity size={13}/> Monitoring console</span><span><CircleHelp size={13}/> Data refreshes every 20 seconds while this page is visible</span></footer>
  </div>
}
