import 'package:flutter/material.dart';
import 'package:flutter_secure_storage/flutter_secure_storage.dart';
import 'package:intl/intl.dart';

import 'core/api_client.dart';
import 'core/secure_session.dart';
import 'core/theme.dart';

void main() {
  const session = SecureSession(FlutterSecureStorage());
  final apiClient = ApiClient(
    baseUrl: const String.fromEnvironment('API_BASE_URL', defaultValue: 'http://localhost:8080'),
    tokenProvider: session.accessToken,
  );
  runApp(HospiGoApp(apiClient: apiClient, session: session));
}

class HospiGoApp extends StatefulWidget {
  const HospiGoApp({super.key, required this.apiClient, required this.session});

  final ApiClient apiClient;
  final SecureSession session;

  @override
  State<HospiGoApp> createState() => _HospiGoAppState();
}

class _HospiGoAppState extends State<HospiGoApp> {
  final _navigatorKey = GlobalKey<NavigatorState>();
  ThemeMode _themeMode = ThemeMode.light;

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'HospiGo',
      debugShowCheckedModeBanner: false,
      navigatorKey: _navigatorKey,
      theme: HospiGoTheme.light(),
      darkTheme: HospiGoTheme.dark(),
      themeMode: _themeMode,
      home: SplashScreen(
        onReady: () => _navigatorKey.currentState?.pushReplacement(
          MaterialPageRoute(
            builder: (_) => LoginScreen(
              onLoggedIn: () => _navigatorKey.currentState?.pushReplacement(
                MaterialPageRoute(
                  builder: (_) => PatientShell(
                    onToggleTheme: () => setState(() {
                      _themeMode = _themeMode == ThemeMode.dark ? ThemeMode.light : ThemeMode.dark;
                    }),
                  ),
                ),
              ),
            ),
          ),
        ),
      ),
    );
  }
}

class SplashScreen extends StatefulWidget {
  const SplashScreen({super.key, required this.onReady});

  final VoidCallback onReady;

  @override
  State<SplashScreen> createState() => _SplashScreenState();
}

class _SplashScreenState extends State<SplashScreen> {
  @override
  void initState() {
    super.initState();
    Future<void>.delayed(const Duration(milliseconds: 800), widget.onReady);
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      body: Center(
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            Container(
              width: 76,
              height: 76,
              decoration: BoxDecoration(
                color: Theme.of(context).colorScheme.primary,
                borderRadius: BorderRadius.circular(18),
              ),
              child: const Icon(Icons.local_hospital, color: Colors.white, size: 38),
            ),
            const SizedBox(height: 18),
            Text('HospiGo', style: Theme.of(context).textTheme.headlineMedium?.copyWith(fontWeight: FontWeight.w800)),
            const SizedBox(height: 6),
            Text('Book smart. See better.', style: Theme.of(context).textTheme.bodyMedium),
          ],
        ),
      ),
    );
  }
}

class LoginScreen extends StatelessWidget {
  const LoginScreen({super.key, required this.onLoggedIn});

  final VoidCallback onLoggedIn;

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Patient Login')),
      body: SafeArea(
        child: ListView(
          padding: const EdgeInsets.all(20),
          children: [
            TextField(
              keyboardType: TextInputType.phone,
              decoration: InputDecoration(
                labelText: 'Mobile number',
                prefixIcon: const Icon(Icons.phone_outlined),
                border: OutlineInputBorder(borderRadius: BorderRadius.circular(8)),
              ),
            ),
            const SizedBox(height: 12),
            TextField(
              obscureText: true,
              decoration: InputDecoration(
                labelText: 'Password',
                prefixIcon: const Icon(Icons.lock_outline),
                border: OutlineInputBorder(borderRadius: BorderRadius.circular(8)),
              ),
            ),
            const SizedBox(height: 16),
            FilledButton.icon(
              onPressed: onLoggedIn,
              icon: const Icon(Icons.login),
              label: const Text('Continue'),
            ),
            const SizedBox(height: 12),
            OutlinedButton.icon(
              onPressed: () => Navigator.of(context).push(
                MaterialPageRoute(builder: (_) => OtpVerificationScreen(onVerified: onLoggedIn)),
              ),
              icon: const Icon(Icons.sms_outlined),
              label: const Text('Verify with OTP'),
            ),
          ],
        ),
      ),
    );
  }
}

class OtpVerificationScreen extends StatelessWidget {
  const OtpVerificationScreen({super.key, required this.onVerified});

  final VoidCallback onVerified;

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('OTP Verification')),
      body: Padding(
        padding: const EdgeInsets.all(20),
        child: Column(
          children: [
            TextField(
              maxLength: 6,
              keyboardType: TextInputType.number,
              decoration: InputDecoration(
                labelText: 'Enter OTP',
                prefixIcon: const Icon(Icons.password),
                border: OutlineInputBorder(borderRadius: BorderRadius.circular(8)),
              ),
            ),
            FilledButton.icon(onPressed: onVerified, icon: const Icon(Icons.verified), label: const Text('Verify')),
          ],
        ),
      ),
    );
  }
}

class PatientShell extends StatefulWidget {
  const PatientShell({super.key, required this.onToggleTheme});

  final VoidCallback onToggleTheme;

  @override
  State<PatientShell> createState() => _PatientShellState();
}

class _PatientShellState extends State<PatientShell> {
  int _index = 0;

  @override
  Widget build(BuildContext context) {
    final pages = [
      HomeDashboard(onToggleTheme: widget.onToggleTheme),
      const SearchDoctorsPage(),
      const AppointmentHistoryPage(),
      const ProfileSettingsPage(),
    ];
    return Scaffold(
      body: pages[_index],
      bottomNavigationBar: NavigationBar(
        selectedIndex: _index,
        onDestinationSelected: (value) => setState(() => _index = value),
        destinations: const [
          NavigationDestination(icon: Icon(Icons.home_outlined), selectedIcon: Icon(Icons.home), label: 'Home'),
          NavigationDestination(icon: Icon(Icons.search), label: 'Search'),
          NavigationDestination(icon: Icon(Icons.calendar_month_outlined), label: 'Bookings'),
          NavigationDestination(icon: Icon(Icons.person_outline), selectedIcon: Icon(Icons.person), label: 'Profile'),
        ],
      ),
    );
  }
}

class HomeDashboard extends StatelessWidget {
  const HomeDashboard({super.key, required this.onToggleTheme});

  final VoidCallback onToggleTheme;

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('Hello, Rahul'),
        actions: [
          IconButton(onPressed: onToggleTheme, icon: const Icon(Icons.dark_mode_outlined), tooltip: 'Theme'),
          IconButton(onPressed: () {}, icon: const Icon(Icons.notifications_outlined), tooltip: 'Notifications'),
        ],
      ),
      body: ListView(
        padding: const EdgeInsets.all(16),
        children: [
          SearchBar(
            hintText: 'Search hospitals, doctors, specialities',
            leading: const Icon(Icons.search),
            onSubmitted: (_) {},
          ),
          const SizedBox(height: 16),
          _QuickBookingCard(),
          const SizedBox(height: 16),
          const Text('Upcoming Appointment', style: TextStyle(fontWeight: FontWeight.w700)),
          const SizedBox(height: 8),
          AppointmentTile(
            doctor: 'Dr. Priya Sharma',
            specialty: 'Cardiologist',
            hospital: 'City Care Hospital',
            time: DateTime.now().add(const Duration(days: 1, hours: 3)),
            status: 'Confirmed',
          ),
        ],
      ),
    );
  }
}

class _QuickBookingCard extends StatelessWidget {
  @override
  Widget build(BuildContext context) {
    final actions = [
      (Icons.local_hospital_outlined, 'Hospitals'),
      (Icons.medical_services_outlined, 'Doctors'),
      (Icons.grid_view_outlined, 'Specialities'),
      (Icons.biotech_outlined, 'Diagnostics'),
    ];
    return Card(
      child: Padding(
        padding: const EdgeInsets.all(14),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text('Book Appointment', style: Theme.of(context).textTheme.titleMedium?.copyWith(fontWeight: FontWeight.w800)),
            const SizedBox(height: 12),
            Row(
              mainAxisAlignment: MainAxisAlignment.spaceBetween,
              children: actions
                  .map(
                    (action) => Column(
                      children: [
                        IconButton.filledTonal(onPressed: () {}, icon: Icon(action.$1), tooltip: action.$2),
                        Text(action.$2, style: Theme.of(context).textTheme.labelSmall),
                      ],
                    ),
                  )
                  .toList(),
            ),
          ],
        ),
      ),
    );
  }
}

class SearchDoctorsPage extends StatelessWidget {
  const SearchDoctorsPage({super.key});

  @override
  Widget build(BuildContext context) {
    final doctors = [
      ('Dr. Rahul Verma', 'Orthopedics', 'INR 650'),
      ('Dr. Anita Singh', 'Dermatology', 'INR 500'),
      ('Dr. Neha Patel', 'Pediatrics', 'INR 450'),
    ];
    return Scaffold(
      appBar: AppBar(title: const Text('Search Doctors')),
      body: ListView.separated(
        padding: const EdgeInsets.all(16),
        itemBuilder: (_, index) {
          final doctor = doctors[index];
          return ListTile(
            shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(8)),
            tileColor: Theme.of(context).colorScheme.surface,
            leading: CircleAvatar(child: Text(doctor.$1.substring(4, 5))),
            title: Text(doctor.$1),
            subtitle: Text('${doctor.$2}  |  ${doctor.$3}'),
            trailing: FilledButton(onPressed: () => _openBooking(context, doctor.$1), child: const Text('Book')),
          );
        },
        separatorBuilder: (_, __) => const SizedBox(height: 10),
        itemCount: doctors.length,
      ),
    );
  }

  void _openBooking(BuildContext context, String doctor) {
    Navigator.of(context).push(MaterialPageRoute(builder: (_) => SlotBookingPage(doctor: doctor)));
  }
}

class SlotBookingPage extends StatelessWidget {
  const SlotBookingPage({super.key, required this.doctor});

  final String doctor;

  @override
  Widget build(BuildContext context) {
    final slots = ['09:30 AM', '10:00 AM', '10:30 AM', '11:15 AM', '12:00 PM'];
    return Scaffold(
      appBar: AppBar(title: Text(doctor)),
      body: ListView(
        padding: const EdgeInsets.all(16),
        children: [
          const Text('Available Slots', style: TextStyle(fontWeight: FontWeight.w800)),
          const SizedBox(height: 12),
          Wrap(
            spacing: 10,
            runSpacing: 10,
            children: slots
                .map((slot) => ChoiceChip(label: Text(slot), selected: slot == '10:00 AM', onSelected: (_) {}))
                .toList(),
          ),
          const SizedBox(height: 20),
          FilledButton.icon(
            onPressed: () => Navigator.of(context).push(MaterialPageRoute(builder: (_) => const PaymentPage())),
            icon: const Icon(Icons.payment),
            label: const Text('Continue to Payment'),
          ),
        ],
      ),
    );
  }
}

class PaymentPage extends StatelessWidget {
  const PaymentPage({super.key});

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Payment')),
      body: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            const ListTile(
              leading: Icon(Icons.account_balance_wallet_outlined),
              title: Text('Consultation fee'),
              trailing: Text('INR 600'),
            ),
            const Spacer(),
            FilledButton.icon(
              onPressed: () => Navigator.of(context).pushReplacement(
                MaterialPageRoute(builder: (_) => const BookingConfirmationPage()),
              ),
              icon: const Icon(Icons.lock),
              label: const Text('Pay Securely'),
            ),
          ],
        ),
      ),
    );
  }
}

class BookingConfirmationPage extends StatelessWidget {
  const BookingConfirmationPage({super.key});

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      body: Center(
        child: Padding(
          padding: const EdgeInsets.all(24),
          child: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              Icon(Icons.check_circle, color: Theme.of(context).colorScheme.primary, size: 72),
              const SizedBox(height: 16),
              Text('Booking Confirmed', style: Theme.of(context).textTheme.headlineSmall),
              const SizedBox(height: 8),
              const Text('Confirmation sent by WhatsApp, SMS, email, and push notification.', textAlign: TextAlign.center),
              const SizedBox(height: 20),
              FilledButton(onPressed: () => Navigator.of(context).popUntil((route) => route.isFirst), child: const Text('Done')),
            ],
          ),
        ),
      ),
    );
  }
}

class AppointmentHistoryPage extends StatelessWidget {
  const AppointmentHistoryPage({super.key});

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Appointment History')),
      body: ListView(
        padding: const EdgeInsets.all(16),
        children: [
          AppointmentTile(
            doctor: 'Dr. Priya Sharma',
            specialty: 'Cardiologist',
            hospital: 'City Care Hospital',
            time: DateTime.now().subtract(const Duration(days: 7)),
            status: 'Completed',
          ),
          const SizedBox(height: 10),
          AppointmentTile(
            doctor: 'Dr. Anita Singh',
            specialty: 'Dermatologist',
            hospital: 'Metro Health',
            time: DateTime.now().subtract(const Duration(days: 21)),
            status: 'Cancelled',
          ),
        ],
      ),
    );
  }
}

class AppointmentTile extends StatelessWidget {
  const AppointmentTile({
    super.key,
    required this.doctor,
    required this.specialty,
    required this.hospital,
    required this.time,
    required this.status,
  });

  final String doctor;
  final String specialty;
  final String hospital;
  final DateTime time;
  final String status;

  @override
  Widget build(BuildContext context) {
    return Card(
      child: ListTile(
        leading: const CircleAvatar(child: Icon(Icons.person_outline)),
        title: Text(doctor),
        subtitle: Text('$specialty\n${DateFormat('dd MMM yyyy, hh:mm a').format(time)}\n$hospital'),
        isThreeLine: true,
        trailing: Chip(label: Text(status)),
      ),
    );
  }
}

class ProfileSettingsPage extends StatelessWidget {
  const ProfileSettingsPage({super.key});

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Profile Settings')),
      body: ListView(
        children: const [
          ListTile(leading: Icon(Icons.person_outline), title: Text('Patient profile')),
          ListTile(leading: Icon(Icons.location_on_outlined), title: Text('Addresses')),
          ListTile(leading: Icon(Icons.emergency_outlined), title: Text('Emergency contacts')),
          ListTile(leading: Icon(Icons.star_outline), title: Text('Ratings and reviews')),
          ListTile(leading: Icon(Icons.logout), title: Text('Logout')),
        ],
      ),
    );
  }
}
