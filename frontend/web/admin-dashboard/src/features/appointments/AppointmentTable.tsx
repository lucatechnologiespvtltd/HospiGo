import { StatusPill } from '../../components/StatusPill';

const appointments = [
  { patient: 'Rahul Verma', doctor: 'Dr. Priya Sharma', date: '24 May', time: '11:00 AM', status: 'Confirmed' },
  { patient: 'Anita Singh', doctor: 'Dr. Anil Kumar', date: '24 May', time: '12:30 PM', status: 'Confirmed' },
  { patient: 'Neha Patel', doctor: 'Dr. Rahul Verma', date: '24 May', time: '02:00 PM', status: 'Pending' },
  { patient: 'Vikram Joshi', doctor: 'Dr. Priya Sharma', date: '24 May', time: '03:30 PM', status: 'Confirmed' },
] as const;

export function AppointmentTable() {
  return (
    <section className="panel table-panel">
      <div className="panel-heading">
        <h2>Appointments</h2>
        <button type="button" className="icon-button text-button">View all</button>
      </div>
      <div className="table-wrap">
        <table>
          <thead>
            <tr>
              <th>Patient</th>
              <th>Doctor</th>
              <th>Date</th>
              <th>Time</th>
              <th>Status</th>
            </tr>
          </thead>
          <tbody>
            {appointments.map((appointment) => (
              <tr key={`${appointment.patient}-${appointment.time}`}>
                <td>{appointment.patient}</td>
                <td>{appointment.doctor}</td>
                <td>{appointment.date}</td>
                <td>{appointment.time}</td>
                <td><StatusPill status={appointment.status} /></td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </section>
  );
}
