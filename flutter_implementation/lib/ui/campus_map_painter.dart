import 'dart:math';
import 'package:flutter/material.dart';
import '../data/campus_models.dart';

class CampusMapPainter extends CustomPainter {
  final double scale;
  final Offset offset;
  final CampusSpot? selectedSpot;
  final double userLat;
  final double userLng;
  final bool isSimulation;
  final CampusSpot? isNavigating;
  final double pulseRadius;
  final double pulseAlpha;

  CampusMapPainter({
    required this.scale,
    required this.offset,
    required this.selectedSpot,
    required this.userLat,
    required this.userLng,
    required this.isSimulation,
    required this.isNavigating,
    required this.pulseRadius,
    required this.pulseAlpha,
  });

  @override
  void paint(Canvas canvas, Size size) {
    final canvasWidth = size.width;
    final canvasHeight = size.height;

    final midX = canvasWidth / 2;
    final midY = canvasHeight / 2;
    final scaleRatio = min(canvasWidth, canvasHeight) / 1000.0;

    // Helper functions for coordinates conversions
    Offset toCanvasCoords(double x, double y) {
      final scaledX = (x - 500.0) * scaleRatio * scale + midX + offset.dx;
      final scaledY = (y - 500.0) * scaleRatio * scale + midY + offset.dy;
      return Offset(scaledX, scaledY);
    }

    Offset gpsToCanvasCoords(double lat, double lng) {
      final latOffset = (lat - CampusData.campusLat) * 1000000.0;
      final lngOffset = (lng - CampusData.campusLng) * 1000000.0;

      final rX = 500.0 + lngOffset * 0.75;
      final rY = 480.0 - latOffset * 1.5;

      return toCanvasCoords(rX, rY);
    }

    // 1. Draw grid lines
    final gridPaint = Paint()
      ..color = const Color(0x1F94A3B8)
      ..strokeWidth = 1.0;

    for (int i = 0; i <= 10; i++) {
      final currentLineVal = i * 100.0;
      final vStart = toCanvasCoords(currentLineVal, 0.0);
      final vEnd = toCanvasCoords(currentLineVal, 1000.0);
      canvas.drawLine(vStart, Offset(vStart.dx, toCanvasCoords(0.0, 1000.0).dy), gridPaint);

      final hStart = toCanvasCoords(0.0, currentLineVal);
      final hEnd = toCanvasCoords(1000.0, currentLineVal);
      canvas.drawLine(hStart, Offset(toCanvasCoords(1000.0, 0.0).dx, hStart.dy), gridPaint);
    }

    // 2. Draw pathways / roads
    final pathways = [
      [const Offset(500, 950), const Offset(500, 480)],
      [const Offset(500, 480), const Offset(150, 480), const Offset(150, 750)],
      [const Offset(500, 480), const Offset(750, 480), const Offset(750, 650)],
      [const Offset(500, 480), const Offset(480, 560), const Offset(520, 820)],
    ];

    for (final road in pathways) {
      for (int idx = 0; idx < road.length - 1; idx++) {
        final start = toCanvasCoords(road[idx].dx, road[idx].dy);
        final end = toCanvasCoords(road[idx + 1].dx, road[idx + 1].dy);

        // Under road shadow/base
        canvas.drawLine(
          start,
          end,
          Paint()
            ..color = const Color(0xFF334155)
            ..strokeWidth = 14.0 * scale
            ..strokeCap = StrokeCap.round,
        );

        // Core road line
        canvas.drawLine(
          start,
          end,
          Paint()
            ..color = const Color(0xFF1E293B)
            ..strokeWidth = 10.0 * scale
            ..strokeCap = StrokeCap.round,
        );
      }
    }

    // 3. Landscape Circular Area
    canvas.drawCircle(
      toCanvasCoords(500.0, 500.0),
      450.0 * scale * scaleRatio,
      Paint()..color = const Color(0x1010B981),
    );

    // 4. Buildings
    final buildings = [
      _BuildingData('Admin', const Offset(500, 480), const Color(0xFF4F46E5)),
      _BuildingData('CSE', const Offset(240, 300), const Color(0xFF10B981)),
      _BuildingData('ENTC', const Offset(740, 300), const Color(0xFF06B6D4)),
      _BuildingData('Library', const Offset(480, 560), const Color(0xFF8B5CF6)),
      _BuildingData('Workshop', const Offset(730, 630), const Color(0xFFF59E0B)),
      _BuildingData('Canteen', const Offset(150, 750), const Color(0xFFEF4444)),
      _BuildingData('Gymkhana', const Offset(520, 820), const Color(0xFFEC4899)),
    ];

    for (final bld in buildings) {
      final pos = toCanvasCoords(bld.center.dx, bld.center.dy);
      final w = 120.0 * scale * scaleRatio;
      final h = 80.0 * scale * scaleRatio;

      // Outer Shadow (3D depth layer)
      canvas.drawRRect(
        RRect.fromRectAndRadius(
          Rect.fromLTWH(pos.dx - w / 2 + 5.0, pos.dy - h / 2 + 5.0, w, h),
          Radius.circular(8.0 * scale),
        ),
        Paint()..color = bld.color.withOpacity(0.3),
      );

      // Main Colored Block
      canvas.drawRRect(
        RRect.fromRectAndRadius(
          Rect.fromLTWH(pos.dx - w / 2, pos.dy - h / 2, w, h),
          Radius.circular(8.0 * scale),
        ),
        Paint()..color = bld.color,
      );

      // Thin White Outline
      canvas.drawRRect(
        RRect.fromRectAndRadius(
          Rect.fromLTWH(pos.dx - w / 2, pos.dy - h / 2, w, h),
          Radius.circular(8.0 * scale),
        ),
        Paint()
          ..color = Colors.white.withOpacity(0.8)
          ..style = PaintingStyle.stroke
          ..strokeWidth = 1.5 * scale,
      );

      // Building text label
      if (scale >= 0.8) {
        final textSpan = TextSpan(
          text: bld.name,
          style: TextStyle(
            color: Colors.white,
            fontSize: (9.0 * scale).clamp(8.0, 15.0),
            fontWeight: FontWeight.bold,
          ),
        );
        final textPainter = TextPainter(
          text: textSpan,
          textDirection: TextDirection.ltr,
        )..layout();

        textPainter.paint(
          canvas,
          Offset(pos.dx - textPainter.width / 2, pos.dy - textPainter.height / 2),
        );
      }
    }

    // 5. Navigation path (glowing dotted dashes)
    final navigatingSpot = isNavigating;
    if (navigatingSpot != null) {
      final start = gpsToCanvasCoords(userLat, userLng);
      final end = toCanvasCoords(navigatingSpot.mapX, navigatingSpot.mapY);

      _drawDashedLine(
        canvas,
        start,
        end,
        Paint()
          ..color = const Color(0xFFF97316).withOpacity(0.4)
          ..strokeWidth = 6.0 * scale
          ..style = PaintingStyle.stroke,
      );

      _drawDashedLine(
        canvas,
        start,
        end,
        Paint()
          ..color = const Color(0xFFF97316)
          ..strokeWidth = 3.0 * scale
          ..style = PaintingStyle.stroke,
      );
    }

    // 6. Highlighted searched spot pin
    final spot = selectedSpot;
    if (spot != null) {
      final pinPos = toCanvasCoords(spot.mapX, spot.mapY);

      // Pulsing halo
      canvas.drawCircle(
        pinPos,
        pulseRadius * scale,
        Paint()..color = const Color(0xFFF97316).withOpacity(pulseAlpha),
      );

      // Outer white ring
      canvas.drawCircle(
        pinPos,
        11.0 * scale,
        Paint()..color = Colors.white,
      );

      // Inner orange point
      canvas.drawCircle(
        pinPos,
        8.0 * scale,
        Paint()..color = const Color(0xFFF97316),
      );

      // Core white center
      canvas.drawCircle(
        pinPos,
        3.0 * scale,
        Paint()..color = Colors.white,
      );
    }

    // 7. User GPS marker (pulsing blue dot)
    final userPos = gpsToCanvasCoords(userLat, userLng);

    if (!isSimulation) {
      // Accuracy sphere
      canvas.drawCircle(
        userPos,
        60.0 * scale * scaleRatio,
        Paint()..color = const Color(0x1F2563EB),
      );
    }

    // Pulsing radar glow
    canvas.drawCircle(
      userPos,
      (pulseRadius + 15.0) * scale,
      Paint()..color = const Color(0xFF3B82F6).withOpacity(pulseAlpha),
    );

    // Inner White Ring
    canvas.drawCircle(
      userPos,
      9.0 * scale,
      Paint()..color = Colors.white,
    );

    // Core Blue Dot
    canvas.drawCircle(
      userPos,
      6.5 * scale,
      Paint()..color = const Color(0xFF3B82F6),
    );
  }

  void _drawDashedLine(Canvas canvas, Offset p1, Offset p2, Paint paint) {
    const dashWidth = 10.0;
    const dashSpace = 10.0;

    final dx = p2.dx - p1.dx;
    final dy = p2.dy - p1.dy;
    final distance = sqrt(dx * dx + dy * dy);

    final xSteps = dx / distance;
    final ySteps = dy / distance;

    double currentDist = 0.0;
    while (currentDist < distance) {
      final startX = p1.dx + xSteps * currentDist;
      final startY = p1.dy + ySteps * currentDist;

      currentDist += dashWidth;
      if (currentDist > distance) {
        currentDist = distance;
      }

      final endX = p1.dx + xSteps * currentDist;
      final endY = p1.dy + ySteps * currentDist;

      canvas.drawLine(Offset(startX, startY), Offset(endX, endY), paint);
      currentDist += dashSpace;
    }
  }

  @override
  bool shouldRepaint(covariant CampusMapPainter oldDelegate) {
    return oldDelegate.scale != scale ||
        oldDelegate.offset != offset ||
        oldDelegate.selectedSpot != selectedSpot ||
        oldDelegate.userLat != userLat ||
        oldDelegate.userLng != userLng ||
        oldDelegate.pulseRadius != pulseRadius ||
        oldDelegate.pulseAlpha != pulseAlpha ||
        oldDelegate.isNavigating != isNavigating;
  }
}

class _BuildingData {
  final String name;
  final Offset center;
  final Color color;

  _BuildingData(this.name, this.center, this.color);
}
