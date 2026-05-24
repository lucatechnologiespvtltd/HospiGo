import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:flutter_secure_storage/flutter_secure_storage.dart';
import 'package:hospigo_patient_app/core/api_client.dart';
import 'package:hospigo_patient_app/core/secure_session.dart';
import 'package:hospigo_patient_app/main.dart';

void main() {
  testWidgets('renders splash screen', (tester) async {
    FlutterSecureStorage.setMockInitialValues({});
    const session = SecureSession(FlutterSecureStorage());
    await tester.pumpWidget(
      HospiGoApp(
        apiClient: ApiClient(baseUrl: 'http://localhost:8080', tokenProvider: session.accessToken),
        session: session,
      ),
    );
    expect(find.text('HospiGo'), findsOneWidget);
    await tester.pump(const Duration(milliseconds: 900));
    await tester.pumpAndSettle();
    expect(find.text('Patient Login'), findsOneWidget);
  });
}
