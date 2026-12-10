import 'package:dart_my/controller/to_do_controller.dart';
import 'package:dart_my/core/storage.dart';
import 'package:dart_my/page/home.dart';
import 'package:dart_my/util/native.dart';
import 'package:dart_my/util/util.dart';
import 'package:flutter/material.dart';

Future<void> main() async {

  WidgetsFlutterBinding.ensureInitialized();

  await StorageCore.init();
  await refreshForeground();

  runApp(const MyApp());
}

class MyApp extends StatelessWidget {
  const MyApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'To do App',
      debugShowCheckedModeBanner: false,
      theme: ThemeData(
        fontFamily: fonts,
        colorScheme: .fromSeed(seedColor: Colors.deepPurple),
      ),
      home: const HomePage(),
    );
  }
}

