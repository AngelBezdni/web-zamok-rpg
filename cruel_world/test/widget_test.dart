import 'package:flutter_test/flutter_test.dart';
import 'package:cruel_world/main.dart';

void main() {
  TestWidgetsFlutterBinding.ensureInitialized();

  testWidgets('shows login screen', (WidgetTester tester) async {
    await tester.pumpWidget(const WorldApp());
    await tester.pump();
    expect(find.text('Этот жестокий мир'), findsWidgets);
  });
}
