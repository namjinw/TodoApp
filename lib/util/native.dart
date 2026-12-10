import 'package:dart_my/util/func.dart';
import 'package:flutter/services.dart';

const channel = MethodChannel('kotlin');
// txt 저장 함수
save(String text) => channel.invokeMethod('save', {'text': text});

// 토스트 호출 함수
toast(String text) => channel.invokeMethod('toast', {'text': text});

// 포그라운드 서비스 시작
startForground({bool t = true}) {
  final todos = getTodayTodos();
  print(todos.length);
  if (t) toast("포그라운드 서비스를 시작하겠습니다.");
  channel.invokeMethod('start-service', {
    'todos': todos.map((e) => e.toJson()).toList(),
  });
}

// 포그라운드 서비스 중지
stopForground({bool t = true}) {
  if(t) toast("포그라운드 서비스를 종료하겠습니다.");

  channel.invokeMethod('stop-service', {
  });
}

// 포그라운드 서비스 시작
Future<bool> statusForeground() async =>
    await channel.invokeMethod('status-service') ?? false;

// 안드로이드 알림 호출
notification(String title, String content) =>
    channel.invokeMethod('notification', {'title': title, 'content': content});

Future<void> refreshForeground() async {
  final status = await statusForeground();
  if (status) {
    await stopForground(t: false);
    await startForground(t: false);
  };
}