import 'package:app/app/MyApp.dart';
import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  Future<void> cargarPantalla(WidgetTester tester) async {
    await tester.pumpWidget(const MyApp());
    await tester.pumpAndSettle();
  }

  testWidgets('el botón de la barra expande y pliega todos los grupos', (
    tester,
  ) async {
    await cargarPantalla(tester);

    final Finder botonGeneral = find.descendant(
      of: find.byType(AppBar),
      matching: find.byType(IconButton),
    );

    expect(find.text('Entidad de ejemplo'), findsNothing);
    await tester.tap(botonGeneral);
    await tester.pumpAndSettle();

    expect(find.text('Recurso cercano de ejemplo'), findsOneWidget);
    expect(find.text('Entidad de ejemplo'), findsOneWidget);
    expect(find.text('Alzira'), findsOneWidget);
    expect(find.text('Otro recurso'), findsOneWidget);

    await tester.tap(botonGeneral);
    await tester.pumpAndSettle();

    expect(find.text('Recurso cercano de ejemplo'), findsNothing);
    expect(find.text('Entidad de ejemplo'), findsNothing);
    expect(find.text('Alzira'), findsNothing);
    expect(find.text('Otro recurso'), findsNothing);
  });

  testWidgets('la vista previa aparece al seleccionar un filtro', (
    tester,
  ) async {
    await cargarPantalla(tester);

    expect(find.text('Vista previa'), findsNothing);
    await tester.tap(find.text('Recursos'));
    await tester.pumpAndSettle();
    await tester.tap(find.text('Entidad de ejemplo'));
    await tester.pumpAndSettle();

    expect(find.text('Vista previa'), findsOneWidget);
    expect(
      find.text('Detalle de muestra para la vista del directorio.'),
      findsOneWidget,
    );
  });

  testWidgets('la búsqueda filtra elementos y deja la barra fija', (
    tester,
  ) async {
    await cargarPantalla(tester);

    final Finder barraBusqueda = find.byType(TextField);
    await tester.enterText(barraBusqueda, 'Centro');
    await tester.pumpAndSettle();

    expect(find.text('Centro de ejemplo'), findsOneWidget);
    expect(find.text('Entidad de ejemplo'), findsNothing);
    expect(barraBusqueda, findsOneWidget);
  });

  testWidgets('en pantalla ancha el detalle aparece junto a los filtros', (
    tester,
  ) async {
    tester.view.physicalSize = const Size(1024, 800);
    tester.view.devicePixelRatio = 1;
    addTearDown(tester.view.resetPhysicalSize);

    await cargarPantalla(tester);

    expect(
      find.text('Selecciona un filtro para ver la vista previa'),
      findsOneWidget,
    );
    await tester.tap(find.text('Recursos'));
    await tester.pumpAndSettle();
    await tester.tap(find.text('Centro de ejemplo'));
    await tester.pumpAndSettle();

    expect(
      find.text('Detalle de muestra para la vista del directorio.'),
      findsOneWidget,
    );
  });
}
