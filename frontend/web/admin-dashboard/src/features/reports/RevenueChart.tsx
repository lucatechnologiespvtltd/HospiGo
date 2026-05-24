import { Area, AreaChart, CartesianGrid, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts';

const data = [
  { day: 'Mon', revenue: 42000 },
  { day: 'Tue', revenue: 51000 },
  { day: 'Wed', revenue: 47000 },
  { day: 'Thu', revenue: 62000 },
  { day: 'Fri', revenue: 58000 },
  { day: 'Sat', revenue: 74000 },
  { day: 'Sun', revenue: 68000 },
];

export function RevenueChart() {
  return (
    <section className="panel chart-panel">
      <div className="panel-heading">
        <h2>Revenue Trend</h2>
        <span>Last 7 days</span>
      </div>
      <ResponsiveContainer width="100%" height={220}>
        <AreaChart data={data} margin={{ left: 0, right: 10, top: 10, bottom: 0 }}>
          <defs>
            <linearGradient id="revenue" x1="0" y1="0" x2="0" y2="1">
              <stop offset="5%" stopColor="#1f7a8c" stopOpacity={0.45} />
              <stop offset="95%" stopColor="#1f7a8c" stopOpacity={0.04} />
            </linearGradient>
          </defs>
          <CartesianGrid strokeDasharray="3 3" stroke="#d9e2ec" />
          <XAxis dataKey="day" axisLine={false} tickLine={false} />
          <YAxis axisLine={false} tickLine={false} width={44} />
          <Tooltip formatter={(value) => [`INR ${Number(value).toLocaleString('en-IN')}`, 'Revenue']} />
          <Area type="monotone" dataKey="revenue" stroke="#1f7a8c" fill="url(#revenue)" strokeWidth={2} />
        </AreaChart>
      </ResponsiveContainer>
    </section>
  );
}
