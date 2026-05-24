import {
  Activity,
  Bell,
  Building2,
  CalendarDays,
  CheckCircle2,
  CreditCard,
  Gauge,
  Menu,
  MessageSquare,
  Settings,
  ShieldCheck,
  Stethoscope,
  UserRoundCog,
  Users,
} from 'lucide-react';

import { MetricTile } from '../components/MetricTile';
import { AppointmentTable } from '../features/appointments/AppointmentTable';
import { RevenueChart } from '../features/reports/RevenueChart';

const navItems = [
  { label: 'Dashboard', icon: Gauge, active: true },
  { label: 'Doctors', icon: Stethoscope },
  { label: 'Slots', icon: CalendarDays },
  { label: 'Appointments', icon: Activity },
  { label: 'Patients', icon: Users },
  { label: 'Payments', icon: CreditCard },
  { label: 'Notifications', icon: Bell },
  { label: 'Reports', icon: ShieldCheck },
  { label: 'Settings', icon: Settings },
];

const doctorQueue = [
  { name: 'Rahul Verma', time: '11:00 AM', status: 'Confirmed' },
  { name: 'Anita Singh', time: '12:30 PM', status: 'Confirmed' },
  { name: 'Neha Patel', time: '02:00 PM', status: 'Pending' },
];

export function App() {
  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="brand">
          <div className="brand-mark"><Building2 size={22} /></div>
          <div>
            <strong>HospiGo</strong>
            <span>Admin</span>
          </div>
        </div>
        <nav aria-label="Primary">
          {navItems.map((item) => (
            <button key={item.label} type="button" className={item.active ? 'active' : ''} title={item.label}>
              <item.icon size={18} />
              <span>{item.label}</span>
            </button>
          ))}
        </nav>
      </aside>

      <main>
        <header className="topbar">
          <button type="button" className="icon-button" title="Menu"><Menu size={20} /></button>
          <div>
            <h1>Hospital Operations</h1>
            <p>City Care Hospital, Bengaluru</p>
          </div>
          <div className="topbar-actions">
            <button type="button" className="icon-button" title="Messages"><MessageSquare size={18} /></button>
            <button type="button" className="icon-button" title="Notifications"><Bell size={18} /></button>
            <button type="button" className="profile-button" title="Account"><UserRoundCog size={18} /> Admin</button>
          </div>
        </header>

        <section className="metrics-grid" aria-label="Hospital metrics">
          <MetricTile label="Total appointments" value="128" change="+12.4% today" icon={CalendarDays} tone="blue" />
          <MetricTile label="Today" value="32" change="8 pending" icon={Activity} tone="teal" />
          <MetricTile label="Revenue" value="INR 45,680" change="+9.8% week" icon={CreditCard} tone="amber" />
          <MetricTile label="Cancelled" value="8" change="-2 from yesterday" icon={Bell} tone="rose" />
        </section>

        <section className="workspace-grid">
          <div className="main-column">
            <AppointmentTable />
            <RevenueChart />
          </div>
          <aside className="side-column">
            <section className="panel">
              <div className="panel-heading">
                <h2>Doctor Panel</h2>
                <span>Daily queue</span>
              </div>
              <div className="queue-list">
                {doctorQueue.map((item) => (
                  <div className="queue-item" key={item.name}>
                    <div>
                      <strong>{item.name}</strong>
                      <span>{item.time}</span>
                    </div>
                    <small>{item.status}</small>
                  </div>
                ))}
              </div>
            </section>

            <section className="panel">
              <div className="panel-heading">
                <h2>Super Admin</h2>
                <span>Platform controls</span>
              </div>
              <div className="task-list">
                <button type="button"><Building2 size={18} /> Manage hospitals</button>
                <button type="button"><Users size={18} /> Manage users</button>
                <button type="button"><CheckCircle2 size={18} /> Approve listings</button>
                <button type="button"><ShieldCheck size={18} /> Reports and disputes</button>
              </div>
            </section>
          </aside>
        </section>
      </main>
    </div>
  );
}
