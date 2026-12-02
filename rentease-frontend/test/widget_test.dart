import 'package:flutter_test/flutter_test.dart';
import 'package:rentease_frontend/main.dart';

void main() {
  testWidgets('RentEase app loads', (WidgetTester tester) async {
    await tester.pumpWidget(const RentEaseApp());

    expect(find.text('RentEase'), findsOneWidget);
  });
}