import 'dart:async';
import 'dart:convert';
import 'dart:io';
import 'dart:math' as math;

import 'package:flutter/services.dart';
import 'package:material_ui/material_ui.dart';
import 'package:http/http.dart' as http;

const _defaultServer = 'http://192.168.0.96:8080';
const _bg = Color(0xFF120E16);
const _panel = Color(0xFF1C1622);
const _line = Color(0xFF3A2D44);
const _text = Color(0xFFF3E9D8);
const _muted = Color(0xFFB7A894);
const _gold = Color(0xFFD7B36A);
const _danger = Color(0xFFC45B5B);
const _ok = Color(0xFF7DAE7A);

void main() {
  WidgetsFlutterBinding.ensureInitialized();
  SystemChrome.setPreferredOrientations(const [
    DeviceOrientation.landscapeLeft,
    DeviceOrientation.landscapeRight,
  ]);
  runApp(const WorldApp());
}

class WorldApp extends StatelessWidget {
  const WorldApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'Этот жестокий мир',
      debugShowCheckedModeBanner: false,
      theme: ThemeData(
        brightness: Brightness.dark,
        scaffoldBackgroundColor: _bg,
        colorScheme: const ColorScheme.dark(
          primary: _gold,
          surface: _panel,
          onPrimary: Color(0xFF1A1208),
          onSurface: _text,
        ),
        appBarTheme: const AppBarTheme(
          backgroundColor: _bg,
          foregroundColor: _gold,
          elevation: 0,
        ),
        inputDecorationTheme: InputDecorationTheme(
          filled: true,
          fillColor: const Color(0xFF100C14),
          border: OutlineInputBorder(
            borderRadius: BorderRadius.circular(10),
            borderSide: const BorderSide(color: _line),
          ),
        ),
      ),
      home: const GameShell(),
    );
  }
}

class ApiException implements Exception {
  ApiException(this.message);
  final String message;
  @override
  String toString() => message;
}

class LocalStore {
  static File get file => File('${Directory.systemTemp.path}/cruel-world-prefs.json');

  static Future<Map<String, String>> read() async {
    try {
      if (!await file.exists()) return {};
      final decoded = jsonDecode(await file.readAsString());
      if (decoded is Map) {
        return decoded.map((key, value) => MapEntry('$key', '$value'));
      }
    } catch (_) {}
    return {};
  }

  static Future<void> write(Map<String, String> values) async {
    await file.writeAsString(jsonEncode(values), flush: true);
  }
}

class WorldApi {
  WorldApi(this.server);
  String server;
  String access = '';
  String refresh = '';
  Directory? cacheDir;
  final Map<String, String> files = {};

  Uri uri(String path) => Uri.parse('${server.replaceAll(RegExp(r'/$'), '')}/api/v1/world$path');

  Future<void> load() async {
    final prefs = await LocalStore.read();
    server = prefs['cw.server'] ?? _defaultServer;
    access = prefs['cw.access'] ?? '';
    refresh = prefs['cw.refresh'] ?? '';
    cacheDir = Directory('${Directory.systemTemp.path}/cruel-world-assets');
    await cacheDir!.create(recursive: true);
  }

  Future<void> _persist() async {
    await LocalStore.write({
      'cw.server': server,
      'cw.access': access,
      'cw.refresh': refresh,
    });
  }

  Future<void> saveServer(String value) async {
    server = value.trim();
    await _persist();
  }

  Future<void> saveTokens(Map data) async {
    access = '${data['accessToken'] ?? ''}';
    refresh = '${data['refreshToken'] ?? ''}';
    await _persist();
  }

  Future<void> clearTokens() async {
    access = '';
    refresh = '';
    await _persist();
  }

  Future<Map<String, dynamic>> request(
    String path, {
    String method = 'GET',
    Object? body,
    bool retried = false,
  }) async {
    final headers = <String, String>{'Content-Type': 'application/json'};
    if (access.isNotEmpty) headers['Authorization'] = 'Bearer $access';
    final encoded = body == null ? null : jsonEncode(body);
    late http.Response response;
    final target = uri(path);
    switch (method) {
      case 'POST':
        response = await http.post(target, headers: headers, body: encoded ?? '{}');
        break;
      case 'PUT':
        response = await http.put(target, headers: headers, body: encoded ?? '{}');
        break;
      default:
        response = await http.get(target, headers: headers);
    }
    if (response.statusCode == 401 && refresh.isNotEmpty && path != '/auth/refresh' && path != '/auth/login' && !retried) {
      final refreshed = await http.post(
        uri('/auth/refresh'),
        headers: {'Content-Type': 'application/json'},
        body: jsonEncode({'refreshToken': refresh}),
      );
      if (refreshed.statusCode >= 200 && refreshed.statusCode < 300) {
        await saveTokens(jsonDecode(refreshed.body) as Map);
        return request(path, method: method, body: body, retried: true);
      }
      await clearTokens();
    }
    final decoded = response.body.isEmpty ? <String, dynamic>{} : jsonDecode(utf8.decode(response.bodyBytes));
    if (response.statusCode < 200 || response.statusCode >= 300) {
      final message = decoded is Map && decoded['error'] != null ? '${decoded['error']}' : 'Запрос не выполнен.';
      throw ApiException(message);
    }
    if (decoded is Map<String, dynamic>) return decoded;
    if (decoded is Map) return Map<String, dynamic>.from(decoded);
    return <String, dynamic>{};
  }

  Future<String> assetPath(String? key) async {
    if (key == null || key.isEmpty || cacheDir == null) return '';
    if (files.containsKey(key)) return files[key]!;
    final safe = key.replaceAll('\\', '/');
    final file = File('${cacheDir!.path}/$safe');
    if (await file.exists() && await file.length() > 0) {
      files[key] = file.path;
      return file.path;
    }
    await file.parent.create(recursive: true);
    final response = await http.get(
      uri('/assets/file/$safe'),
      headers: access.isEmpty ? {} : {'Authorization': 'Bearer $access'},
    );
    if (response.statusCode < 200 || response.statusCode >= 300) return '';
    await file.writeAsBytes(response.bodyBytes, flush: true);
    files[key] = file.path;
    return file.path;
  }
}

class GameShell extends StatefulWidget {
  const GameShell({super.key});
  @override
  State<GameShell> createState() => _GameShellState();
}

class _GameShellState extends State<GameShell> {
  final api = WorldApi(_defaultServer);
  Map<String, dynamic>? me;
  String tab = 'collection';
  String error = '';
  String message = '';
  bool loading = true;
  int? cardId;
  String? battleId;
  Map<String, dynamic>? battle;
  int? selectedActor;
  int? selectedSkill;
  String? selectedAction;
  bool skillOpen = false;
  bool spellOpen = false;
  bool awaitingTarget = false;
  int? inspectedIndex;
  String? defendMode;
  Map<String, dynamic>? raceHint;
  final Set<String> guardMovesDone = {};
  Timer? poll;
  Timer? diceSpin;
  int lastEventSeq = 0;
  String shownClashKey = '';
  bool battleAnimating = false;
  bool diceRolling = false;
  bool diceVisible = false;
  int spinDie = 1;
  Map<String, dynamic>? pendingBattle;
  Map<String, dynamic>? diceClash;
  final GlobalKey battleStageKey = GlobalKey();
  final Map<String, GlobalKey> cardKeys = {};
  String? leapAsset;
  Offset leapAt = Offset.zero;
  double leapHeight = 72;
  bool leapMoving = false;
  String? actingCardId;
  String? struckCardId;
  String deckPane = 'heroes';
  int collectionPage = 0;
  int deckHeroPage = 0;
  int deckSpellPage = 0;
  int draftPage = 0;
  int ratingPage = 0;
  int lobbyPage = 0;
  int skillPage = 0;
  Map<String, dynamic>? collection;
  Map<String, dynamic>? card;
  Map<String, dynamic>? heroTree;
  Map<String, dynamic>? deck;
  Map<String, dynamic>? draft;
  Map<String, dynamic>? lobby;
  Map<String, dynamic>? rating;
  final serverCtrl = TextEditingController(text: _defaultServer);
  final userCtrl = TextEditingController();
  final passCtrl = TextEditingController();
  final selectedCards = <int>{};
  final selectedSpells = <int>{};

  @override
  void initState() {
    super.initState();
    _boot();
  }

  @override
  void dispose() {
    poll?.cancel();
    diceSpin?.cancel();
    serverCtrl.dispose();
    userCtrl.dispose();
    passCtrl.dispose();
    super.dispose();
  }

  Future<void> _boot() async {
    await api.load();
    serverCtrl.text = api.server;
    if (api.access.isNotEmpty) {
      await _reloadMe();
    }
    setState(() => loading = false);
  }

  Future<void> _reloadMe() async {
    try {
      me = await api.request('/me');
      error = '';
      if (me!['cardGameAccess'] == true) {
        if (me!['needsFill'] == true) tab = 'deck';
        final active = me!['activePublicId'];
        if (active != null) {
          battleId = '$active';
          tab = 'battle';
        }
        await _loadTab();
      }
    } catch (e) {
      error = '$e';
      if ('$e'.contains('Войдите') || '$e'.contains('логин') || '$e'.contains('Сессия')) {
        await api.clearTokens();
        me = null;
      }
    }
    if (mounted) setState(() {});
  }

  Future<void> _loadTab() async {
    try {
      error = '';
      if (cardId != null) {
        final data = await api.request('/cards/$cardId');
        card = Map<String, dynamic>.from(data['card'] as Map);
        heroTree = data['heroTree'] is Map ? Map<String, dynamic>.from(data['heroTree'] as Map) : null;
      } else if (tab == 'collection') {
        collection = await api.request('/collection');
        raceHint = collection!['raceHint'] is Map ? Map<String, dynamic>.from(collection!['raceHint'] as Map) : raceHint;
        if (collection!['needsFill'] == true) {
          tab = 'deck';
          await _loadTab();
          return;
        }
      } else if (tab == 'hero') {
        final data = await api.request('/hero');
        card = Map<String, dynamic>.from(data['card'] as Map);
        heroTree = data['heroTree'] is Map ? Map<String, dynamic>.from(data['heroTree'] as Map) : null;
        cardId = card!['playerCardId'] as int?;
      } else if (tab == 'deck') {
        me = await api.request('/me');
        if (me!['needsFill'] == true) {
          draft = await api.request('/draft');
          deck = null;
        } else {
          deck = await api.request('/deck');
          draft = null;
          selectedCards
            ..clear()
            ..addAll(((deck!['deck'] as List?) ?? []).map((row) => (row as Map)['playerCardId'] as int));
          selectedSpells
            ..clear()
            ..addAll(((deck!['spellDeck'] as List?) ?? []).map((row) => (row as Map)['playerSpellId'] as int));
        }
      } else if (tab == 'battle') {
        if (battleId != null) {
          await _acceptBattle(await api.request('/battles/$battleId'), initial: battle == null);
          _startPoll();
        } else {
          lobby = await api.request('/lobby');
          final active = lobby!['activePublicId'];
          if (active != null) {
            battleId = '$active';
            await _acceptBattle(await api.request('/battles/$battleId'), initial: true);
            _startPoll();
          }
        }
      } else if (tab == 'rating') {
        rating = await api.request('/rating');
      }
      message = message;
    } catch (e) {
      error = '$e';
    }
    if (mounted) setState(() {});
  }

  void _startPoll() {
    poll?.cancel();
    poll = Timer.periodic(const Duration(seconds: 2), (_) async {
      if (tab != 'battle' || battleId == null) return;
      try {
        final next = await api.request('/battles/$battleId');
        if (!mounted || tab != 'battle') return;
        await _acceptBattle(next);
      } catch (_) {}
    });
  }

  void _stopBattle() {
    poll?.cancel();
    poll = null;
    diceSpin?.cancel();
    diceSpin = null;
    battleId = null;
    battle = null;
    pendingBattle = null;
    battleAnimating = false;
    diceRolling = false;
    diceVisible = false;
    leapAsset = null;
    actingCardId = null;
    struckCardId = null;
    lastEventSeq = 0;
    shownClashKey = '';
    guardMovesDone.clear();
  }

  String _clashKey(dynamic clash) {
    if (clash is! Map) return '';
    return [
      clash['attackRolled'] == true ? 1 : 0,
      clash['attackDie1'] ?? 0,
      clash['attackDie2'] ?? 0,
      clash['defendRolled'] == true ? 1 : 0,
      clash['defendDie1'] ?? 0,
      clash['defendDie2'] ?? 0,
      clash['summary'] ?? '',
    ].join(':');
  }

  bool _setupEvent(Map event) {
    final kind = '${event['kind']}';
    return kind == 'GUARD' || kind == 'BUFF' || kind == 'HEAL' || kind == 'SPELL_HEAL' || kind == 'MANA' || kind == 'SKIP';
  }

  Future<void> _acceptBattle(Map<String, dynamic> next, {bool initial = false}) async {
    if (!mounted) return;
    if (initial || battle == null) {
      lastEventSeq = (next['eventSeq'] as num?)?.toInt() ?? 0;
      shownClashKey = _clashKey(next['lastClash']);
      setState(() {
        battle = next;
        diceVisible = next['phase'] == 'ROLL' && next['status'] == 'ACTIVE';
      });
      return;
    }
    if (battleAnimating) {
      pendingBattle = next;
      return;
    }
    final events = ((next['events'] as List?) ?? [])
        .whereType<Map>()
        .map((row) => Map<String, dynamic>.from(row))
        .where((row) => ((row['seq'] as num?)?.toInt() ?? 0) > lastEventSeq)
        .toList();
    final nextKey = _clashKey(next['lastClash']);
    final clash = next['lastClash'] is Map ? Map<String, dynamic>.from(next['lastClash'] as Map) : null;
    final diceChanged = clash != null && (clash['attackRolled'] == true || clash['defendRolled'] == true) && nextKey != shownClashKey;
    if (events.isEmpty && !diceChanged) {
      lastEventSeq = math.max(lastEventSeq, (next['eventSeq'] as num?)?.toInt() ?? lastEventSeq);
      setState(() {
        battle = next;
        diceVisible = next['phase'] == 'ROLL' && next['status'] == 'ACTIVE';
      });
      return;
    }
    battleAnimating = true;
    final previousKey = shownClashKey;
    try {
      final setup = events.where(_setupEvent).toList();
      final combat = events.where((event) => !_setupEvent(event)).toList();
      final settled = clash != null && clash['attackRolled'] == true && clash['defendRolled'] == true;
      final holdBoard = settled && (diceChanged || combat.isNotEmpty);
      if (!holdBoard) {
        setState(() {
          battle = next;
          diceVisible = false;
        });
        if (setup.any((event) => event['kind'] == 'GUARD' || event['kind'] == 'BUFF' || event['kind'] == 'HEAL' || event['kind'] == 'SPELL_HEAL')) {
          await Future<void>.delayed(const Duration(milliseconds: 520));
        }
      }
      if (diceChanged) {
        await _playDice(clash, previousKey);
        shownClashKey = nextKey;
      }
      if (combat.isNotEmpty) {
        if (mounted) setState(() => diceVisible = false);
        for (final event in combat) {
          await _playCombat(event, next);
        }
      }
      if (events.isNotEmpty) {
        lastEventSeq = (events.last['seq'] as num?)?.toInt() ?? lastEventSeq;
      } else {
        lastEventSeq = math.max(lastEventSeq, (next['eventSeq'] as num?)?.toInt() ?? lastEventSeq);
      }
    } finally {
      battleAnimating = false;
      diceRolling = false;
      diceSpin?.cancel();
      if (mounted) {
        setState(() {
          battle = next;
          diceVisible = next['phase'] == 'ROLL' && next['status'] == 'ACTIVE';
          leapAsset = null;
          actingCardId = null;
          struckCardId = null;
          diceClash = null;
        });
      }
      final queued = pendingBattle;
      pendingBattle = null;
      if (queued != null) await _acceptBattle(queued);
    }
  }

  Future<void> _playDice(Map<String, dynamic> clash, String previousKey) async {
    final attackNew = clash['attackRolled'] == true && !previousKey.startsWith('1:');
    final defendNew = clash['defendRolled'] == true && previousKey.split(':').elementAtOrNull(3) != '1';
    diceSpin?.cancel();
    if (mounted) {
      setState(() {
        diceClash = clash;
        diceVisible = true;
        diceRolling = attackNew || defendNew;
      });
    }
    if (attackNew || defendNew) {
      diceSpin = Timer.periodic(const Duration(milliseconds: 80), (_) {
        if (mounted) setState(() => spinDie = 1 + math.Random().nextInt(6));
      });
      await Future<void>.delayed(const Duration(milliseconds: 900));
      diceSpin?.cancel();
    }
    if (mounted) setState(() => diceRolling = false);
    final settled = clash['attackRolled'] == true && clash['defendRolled'] == true;
    await Future<void>.delayed(Duration(milliseconds: settled ? 3200 : 2400));
  }

  Map<String, dynamic>? _fighterById(Map<String, dynamic> state, dynamic cardId) {
    if (cardId == null) return null;
    for (final sideName in ['me', 'enemy']) {
      final side = state[sideName];
      if (side is! Map) continue;
      for (final raw in (side['board'] as List?) ?? []) {
        if (raw is Map && raw['playerCardId'] == cardId) return Map<String, dynamic>.from(raw);
      }
    }
    return null;
  }

  Rect? _cardRect(String id) {
    final cardBox = cardKeys[id]?.currentContext?.findRenderObject() as RenderBox?;
    final stageBox = battleStageKey.currentContext?.findRenderObject() as RenderBox?;
    if (cardBox == null || stageBox == null || !cardBox.hasSize) return null;
    final origin = cardBox.localToGlobal(Offset.zero, ancestor: stageBox);
    return origin & cardBox.size;
  }

  Future<void> _playCombat(Map<String, dynamic> event, Map<String, dynamic> state) async {
    final kind = '${event['kind']}';
    final leap = kind == 'ATTACK' || kind == 'CRIT' || kind == 'MISS' || kind == 'CURSE' || kind == 'SPELL_ATTACK' || kind == 'SPELL_CURSE';
    final actor = _fighterById(state, event['actorCardId']) ?? _fighterById(battle ?? {}, event['actorCardId']);
    final actorId = '${event['actorCardId'] ?? ''}';
    final targetId = '${event['targetCardId'] ?? ''}';
    if (leap && targetId.isNotEmpty && targetId != 'null') {
      setState(() {
        actingCardId = actorId;
        struckCardId = targetId;
      });
    }
    if (leap && actor != null) {
      final from = _cardRect(actorId);
      final to = _cardRect(targetId);
      final idle = '${actor['idleSpriteKey'] ?? actor['attackSpriteKey'] ?? ''}';
      if (from != null && to != null && idle.isNotEmpty) {
        final pose = '${event['pose'] ?? (kind.contains('CURSE') ? 'cast' : 'attack')}';
        final poseKey = pose == 'cast'
            ? '${actor['castSpriteKey'] ?? idle}'
            : '${actor['attackSpriteKey'] ?? idle}';
        setState(() {
          actingCardId = actorId;
          struckCardId = targetId;
          leapAsset = idle;
          leapHeight = math.max(64, from.height * 1.05);
          leapAt = Offset(from.center.dx, from.top);
          leapMoving = false;
        });
        await Future<void>.delayed(const Duration(milliseconds: 420));
        if (!mounted) return;
        final aimed = _cardRect(targetId) ?? to;
        setState(() {
          leapMoving = true;
          leapAt = Offset(aimed.center.dx + ((event['miss'] == true || kind == 'MISS') ? 16 : 0), aimed.top);
        });
        await Future<void>.delayed(const Duration(milliseconds: 1100));
        if (!mounted) return;
        setState(() => leapAsset = poseKey);
        await Future<void>.delayed(const Duration(milliseconds: 860));
        if (!mounted) return;
        setState(() => leapAt = Offset(from.center.dx, from.top));
        await Future<void>.delayed(const Duration(milliseconds: 980));
        if (mounted) setState(() => leapAsset = null);
        return;
      }
    }
    await Future<void>.delayed(const Duration(milliseconds: 420));
  }

  Future<void> _rollDice() async {
    if (diceRolling || battleAnimating || battleId == null) return;
      setState(() {
        diceRolling = true;
        diceVisible = true;
        diceClash = battle?['lastClash'] is Map ? Map<String, dynamic>.from(battle!['lastClash'] as Map) : <String, dynamic>{};
      });
    diceSpin?.cancel();
    diceSpin = Timer.periodic(const Duration(milliseconds: 80), (_) {
      if (mounted) setState(() => spinDie = 1 + math.Random().nextInt(6));
    });
    try {
      final next = await api.request('/battles/$battleId/roll', method: 'POST');
      diceSpin?.cancel();
      await _acceptBattle(next);
    } catch (e) {
      diceSpin?.cancel();
      if (mounted) {
        setState(() {
          diceRolling = false;
          error = '$e';
        });
      }
    }
  }

  Future<void> _login() async {
    setState(() {
      loading = true;
      error = '';
    });
    try {
      await api.saveServer(serverCtrl.text);
      final data = await api.request('/auth/login', method: 'POST', body: {
        'username': userCtrl.text.trim(),
        'password': passCtrl.text,
      });
      await api.saveTokens(data);
      passCtrl.clear();
      await _reloadMe();
    } catch (e) {
      error = '$e';
    }
    if (mounted) setState(() => loading = false);
  }

  Future<void> _logout() async {
    try {
      await api.request('/auth/logout', method: 'POST', body: {'refreshToken': api.refresh});
    } catch (_) {}
    await api.clearTokens();
    _stopBattle();
    setState(() {
      me = null;
      cardId = null;
      tab = 'collection';
    });
  }

  Future<void> _run(Future<void> Function() action) async {
    try {
      error = '';
      await action();
      await _loadTab();
    } catch (e) {
      setState(() => error = '$e');
    }
  }

  @override
  Widget build(BuildContext context) {
    if (loading) {
      return const Scaffold(body: Center(child: CircularProgressIndicator(color: _gold)));
    }
    if (api.access.isEmpty || me == null) return _loginPage();
    if (me!['cardGameAccess'] != true) return _accessPage();
    final inBattle = tab == 'battle' && battleId != null;
    final onHome = tab == 'collection' && cardId == null;
    return Scaffold(
      appBar: inBattle
          ? null
          : AppBar(
              toolbarHeight: 40,
              leading: onHome
                  ? null
                  : IconButton(
                      tooltip: 'На главную',
                      onPressed: _goHome,
                      icon: const Icon(Icons.home_outlined, color: _gold),
                    ),
              title: Text(onHome ? 'Этот жестокий мир' : _sectionTitle()),
              actions: [
                TextButton(onPressed: _showRaceHint, child: const Text('Расы', style: TextStyle(color: _gold))),
                TextButton(onPressed: _logout, child: const Text('Выход', style: TextStyle(color: _text))),
              ],
            ),
      body: SafeArea(
        child: Column(
          children: [
            if (error.isNotEmpty)
              Padding(
                padding: const EdgeInsets.fromLTRB(12, 0, 12, 4),
                child: Text(error, style: const TextStyle(color: _danger)),
              ),
            if (message.isNotEmpty)
              Padding(
                padding: const EdgeInsets.fromLTRB(12, 0, 12, 4),
                child: Text(message, style: const TextStyle(color: _ok)),
              ),
            Expanded(child: _body()),
          ],
        ),
      ),
    );
  }

  bool get _inBattle => tab == 'battle' && battleId != null;

  String _sectionTitle() {
    return switch (tab) {
      'hero' => 'Герой',
      'deck' => 'Колода',
      'battle' => 'Бой',
      'rating' => 'Рейтинг',
      _ => 'Карта',
    };
  }

  Future<void> _goHome() async {
    if (_inBattle) return;
    setState(() {
      tab = 'collection';
      cardId = null;
      card = null;
      message = '';
      error = '';
    });
    await _loadTab();
  }

  Future<void> _openSection(String next) async {
    if (_inBattle) return;
    setState(() {
      tab = next;
      cardId = null;
      card = null;
      message = '';
      error = '';
    });
    await _loadTab();
  }

  Widget _homeNav() {
    const items = [
      ('hero', 'Герой'),
      ('deck', 'Колода'),
      ('battle', 'Бой'),
      ('rating', 'Рейтинг'),
    ];
    return Padding(
      padding: const EdgeInsets.only(top: 6),
      child: Row(
        children: [
          for (final item in items)
            Expanded(
              child: Padding(
                padding: const EdgeInsets.symmetric(horizontal: 3),
                child: OutlinedButton(
                  onPressed: () => _openSection(item.$1),
                  child: Text(item.$2),
                ),
              ),
            ),
        ],
      ),
    );
  }

  Widget _loginPage() {
    return Scaffold(
      body: Padding(
        padding: const EdgeInsets.all(20),
        child: Row(
          children: [
            const Expanded(
              child: Column(
                mainAxisAlignment: MainAxisAlignment.center,
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text('Этот жестокий мир', style: TextStyle(color: _gold, fontSize: 26, fontWeight: FontWeight.w700)),
                  SizedBox(height: 8),
                  Text('Вход тем же логином и паролем, что на сайте.', style: TextStyle(color: _muted)),
                  SizedBox(height: 12),
                  Text('На эмуляторе укажите http://10.0.2.2:8080. На телефоне — адрес компьютера в той же сети.', style: TextStyle(color: _muted, fontSize: 13)),
                ],
              ),
            ),
            const SizedBox(width: 24),
            Expanded(
              child: Column(
                mainAxisAlignment: MainAxisAlignment.center,
                children: [
                  TextField(controller: serverCtrl, decoration: const InputDecoration(labelText: 'Адрес сервера')),
                  const SizedBox(height: 12),
                  TextField(controller: userCtrl, decoration: const InputDecoration(labelText: 'Логин, почта или Telegram @username')),
                  const SizedBox(height: 12),
                  TextField(controller: passCtrl, obscureText: true, decoration: const InputDecoration(labelText: 'Пароль')),
                  if (error.isNotEmpty) Padding(padding: const EdgeInsets.only(top: 12), child: Text(error, style: const TextStyle(color: _danger))),
                  const SizedBox(height: 16),
                  FilledButton(onPressed: _login, child: const Text('Войти')),
                ],
              ),
            ),
          ],
        ),
      ),
    );
  }

  Widget _accessPage() {
    return Scaffold(
      appBar: AppBar(title: const Text('Этот жестокий мир'), actions: [
        TextButton(onPressed: _logout, child: const Text('Выход', style: TextStyle(color: _text))),
      ]),
      body: const Padding(
        padding: EdgeInsets.all(20),
        child: Text('Купите доступ к «Этому жестокому миру» на сайте, затем войдите снова. Аккаунт тот же.', style: TextStyle(color: _text, height: 1.4)),
      ),
    );
  }

  Widget _body() {
    if (cardId != null && card != null && tab != 'hero') return _cardPage();
    switch (tab) {
      case 'hero':
        return card == null ? const Center(child: CircularProgressIndicator(color: _gold)) : _cardPage();
      case 'deck':
        return draft != null ? _draftPage() : _deckPage();
      case 'battle':
        return battle != null ? _battlePage() : _lobbyPage();
      case 'rating':
        return _ratingPage();
      default:
        return _collectionPage();
    }
  }

  Widget _pager(int page, int pages, ValueChanged<int> onPage) {
    if (pages <= 1) return const SizedBox.shrink();
    return Padding(
      padding: const EdgeInsets.only(top: 2),
      child: Row(
        mainAxisAlignment: MainAxisAlignment.center,
        children: [
          TextButton(onPressed: page > 0 ? () => onPage(page - 1) : null, child: const Text('Назад')),
          Text('Экран ${page + 1} из $pages', style: const TextStyle(color: _muted, fontSize: 12)),
          TextButton(onPressed: page < pages - 1 ? () => onPage(page + 1) : null, child: const Text('Дальше')),
        ],
      ),
    );
  }

  Widget _pagedGrid({
    required List items,
    required int page,
    required ValueChanged<int> onPage,
    required int maxColumns,
    required double minHeight,
    required Widget Function(dynamic item) tile,
  }) {
    return LayoutBuilder(
      builder: (context, box) {
        const gap = 6.0;
        const pagerSpace = 36.0;
        final count = items.length;
        final baseColumns = math.min(maxColumns, math.max(count, 1));
        var areaHeight = box.maxHeight;
        var rowsFit = math.max(1, ((areaHeight + gap) / (minHeight + gap)).floor());
        var capacity = math.max(1, baseColumns * rowsFit);
        if (count > capacity) {
          areaHeight = math.max(minHeight, box.maxHeight - pagerSpace);
          rowsFit = math.max(1, ((areaHeight + gap) / (minHeight + gap)).floor());
          capacity = math.max(1, baseColumns * rowsFit);
        }
        final pages = math.max(1, (count / capacity).ceil());
        final safePage = page.clamp(0, pages - 1);
        if (safePage != page) {
          WidgetsBinding.instance.addPostFrameCallback((_) => onPage(safePage));
        }
        final shown = items.skip(safePage * capacity).take(capacity).toList();
        final columns = pages == 1 && count <= maxColumns ? math.max(count, 1) : baseColumns;
        final rows = math.max(1, (math.max(shown.length, 1) + columns - 1) ~/ columns);
        final cardW = (box.maxWidth - gap * (columns - 1)) / columns;
        final cardH = (areaHeight - gap * (rows - 1)) / rows;
        return Column(
          children: [
            Expanded(
              child: Column(
                children: [
                  for (var row = 0; row < rows; row++) ...[
                    if (row > 0) const SizedBox(height: gap),
                    SizedBox(
                      height: cardH,
                      child: Row(
                        children: [
                          for (var col = 0; col < columns; col++) ...[
                            if (col > 0) const SizedBox(width: gap),
                            SizedBox(
                              width: cardW,
                              height: cardH,
                              child: row * columns + col >= shown.length ? const SizedBox.shrink() : tile(shown[row * columns + col]),
                            ),
                          ],
                        ],
                      ),
                    ),
                  ],
                ],
              ),
            ),
            _pager(safePage, pages, onPage),
          ],
        );
      },
    );
  }

  Widget _collectionPage() {
    final cards = (collection?['cards'] as List?) ?? [];
    return Padding(
      padding: const EdgeInsets.fromLTRB(8, 4, 8, 6),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Text('${me?['username']} · рейтинг ${me?['rating']}', style: const TextStyle(color: _muted, fontSize: 12)),
          const SizedBox(height: 4),
          Expanded(
            child: _pagedGrid(
              items: cards,
              page: collectionPage,
              onPage: (value) => setState(() => collectionPage = value),
              maxColumns: 5,
              minHeight: 140,
              tile: (raw) {
                final item = Map<String, dynamic>.from(raw as Map);
                return InkWell(
                  onTap: () async {
                    setState(() => cardId = item['playerCardId'] as int);
                    await _loadTab();
                  },
                  child: _heroCard(item),
                );
              },
            ),
          ),
          _homeNav(),
        ],
      ),
    );
  }

  Widget _heroCard(Map<String, dynamic> row) {
    return Container(
      decoration: BoxDecoration(color: const Color(0xFF140F18), border: Border.all(color: _line), borderRadius: BorderRadius.circular(14)),
      clipBehavior: Clip.antiAlias,
      child: Stack(
        fit: StackFit.expand,
        children: [
          AssetImageBox(api: api, assetKey: '${row['assetKey'] ?? ''}'),
          Align(
            alignment: Alignment.bottomCenter,
            child: Container(
              width: double.infinity,
              color: const Color(0xC708060C),
              padding: const EdgeInsets.all(6),
              child: Column(
                mainAxisSize: MainAxisSize.min,
                crossAxisAlignment: CrossAxisAlignment.stretch,
                children: [
                  Text('${row['name']}', maxLines: 1, overflow: TextOverflow.ellipsis, style: const TextStyle(fontWeight: FontWeight.w700)),
                  Text('${row['raceName']} · ${row['className']} · ${row['rarityLabel']}', maxLines: 1, overflow: TextOverflow.ellipsis, style: const TextStyle(color: _muted, fontSize: 11)),
                  _vitalBars(row, battle: false),
                ],
              ),
            ),
          ),
        ],
      ),
    );
  }

  Widget _cardPage() {
    final row = card!;
    final skills = (row['skills'] as List?) ?? [];
    return Padding(
      padding: const EdgeInsets.all(12),
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
        SizedBox(width: 180, child: AssetImageBox(api: api, assetKey: '${row['assetKey'] ?? ''}')),
        const SizedBox(width: 12),
        Expanded(
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
        if (tab != 'hero')
          Align(
            alignment: Alignment.centerLeft,
            child: TextButton(
              onPressed: () async {
                setState(() {
                  cardId = null;
                  card = null;
                });
                await _loadTab();
              },
              child: const Text('Назад'),
            ),
          ),
        Text('${row['name']}', style: const TextStyle(fontSize: 22, fontWeight: FontWeight.w700)),
        Text('Редкость: ${row['rarityLabel']}', style: const TextStyle(color: _gold)),
        Text('${row['raceName']} · ${row['className']} · ${row['stars']}★', style: const TextStyle(color: _muted)),
        _vitalBars(row, battle: false),
        const SizedBox(height: 8),
        Expanded(
          child: LayoutBuilder(
            builder: (context, box) {
              final perPage = math.max(1, (box.maxWidth / 118).floor());
              final pages = math.max(1, (skills.length / perPage).ceil());
              final safePage = skillPage.clamp(0, pages - 1);
              final shown = skills.skip(safePage * perPage).take(perPage).toList();
              return Column(
                children: [
                  Expanded(
                    child: Row(
                      children: [
                        for (var i = 0; i < shown.length; i++) ...[
                          if (i > 0) const SizedBox(width: 8),
                          Expanded(child: _skillTile(Map<String, dynamic>.from(shown[i] as Map))),
                        ],
                      ],
                    ),
                  ),
                  _pager(safePage, pages, (value) => setState(() => skillPage = value)),
                ],
              );
            },
          ),
        ),
        const SizedBox(height: 12),
        Wrap(
          spacing: 8,
          children: [
            if (row['canMerge'] == true)
              FilledButton(onPressed: () => _run(() async { await api.request('/cards/${row['playerCardId']}/merge', method: 'POST'); }), child: const Text('Слить копии')),
            if (row['canTrain'] == true)
              FilledButton(onPressed: () => _run(() async { await api.request('/cards/${row['playerCardId']}/train', method: 'POST'); }), child: const Text('Обучить')),
            if (row['canConvert'] == true)
              OutlinedButton(onPressed: () => _run(() async { await api.request('/cards/${row['playerCardId']}/convert', method: 'POST'); }), child: const Text('Копия в опыт')),
          ],
        ),
        if (row['mainHero'] == true && heroTree != null) _heroTree(),
            ],
          ),
        ),
        ],
      ),
    );
  }

  Widget _skillTile(Map<String, dynamic> skill) {
    final open = skill['open'] == true;
    return Container(
      padding: const EdgeInsets.all(6),
      decoration: BoxDecoration(color: const Color(0xFF140F18), border: Border.all(color: _line), borderRadius: BorderRadius.circular(10)),
      child: Column(
        children: [
          AssetImageBox(api: api, assetKey: '${skill['assetKey'] ?? ''}', height: 72),
          Text(open ? '${skill['name']}' : 'Закрыто', textAlign: TextAlign.center, style: const TextStyle(fontSize: 12)),
          Text(open ? '${skill['brief'] ?? skill['effect'] ?? '${skill['manaCost']} манны'}' : '${skill['slot']}★', style: const TextStyle(color: _muted, fontSize: 11)),
        ],
      ),
    );
  }

  Widget _heroTree() {
    final branches = (heroTree!['branches'] as List?) ?? [];
    return Container(
      margin: const EdgeInsets.only(top: 6),
      padding: const EdgeInsets.fromLTRB(8, 6, 8, 6),
      decoration: BoxDecoration(color: _panel, border: Border.all(color: _line), borderRadius: BorderRadius.circular(16)),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Text('Дерево героя · очки ${heroTree!['skillPoints']}', style: const TextStyle(fontWeight: FontWeight.w700)),
          for (final raw in branches)
            Builder(builder: (context) {
              final branch = Map<String, dynamic>.from(raw as Map);
              final rank = branch['rank'] as int? ?? 0;
              return Padding(
                padding: const EdgeInsets.only(top: 4),
                child: Row(
                  children: [
                    Expanded(child: Text('${branch['name']} · ранг $rank')),
                    if (rank < 3)
                      FilledButton(
                        onPressed: () => _run(() async {
                          await api.request('/hero/upgrade', method: 'POST', body: {
                            'cardId': card!['playerCardId'],
                            'branch': branch['code'],
                          });
                        }),
                        child: Text('Улучшить за ${branch['nextCost']}'),
                      ),
                  ],
                ),
              );
            }),
        ],
      ),
    );
  }

  Widget _draftPage() {
    final offer = (draft?['offer'] as List?) ?? [];
    return Padding(
      padding: const EdgeInsets.all(16),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
        Text(draft?['refill'] == true ? 'Добор карт' : 'Стартовые карты', style: const TextStyle(fontSize: 22, fontWeight: FontWeight.w700)),
        Text('Откройте ${draft?['cardsNeeded']}. Уже открыто ${draft?['openedCount']}.', style: const TextStyle(color: _muted)),
        const SizedBox(height: 12),
        Expanded(
          child: _pagedGrid(
            items: offer,
            page: draftPage,
            onPage: (value) => setState(() => draftPage = value),
            maxColumns: 6,
            minHeight: 92,
            tile: (raw) {
              final row = Map<String, dynamic>.from(raw as Map);
              if (row['opened'] == true) {
                return Column(children: [
                  Expanded(child: AssetImageBox(api: api, assetKey: '${row['assetKey'] ?? ''}')),
                  Text('${row['name']}', maxLines: 2, overflow: TextOverflow.ellipsis, style: const TextStyle(fontSize: 12)),
                ]);
              }
              return FilledButton(
                onPressed: () => _run(() async {
                  await api.request('/draft/open', method: 'POST', body: {'slot': row['slot']});
                }),
                child: const Text('Карта'),
              );
            },
          ),
        ),
        ],
      ),
    );
  }

  Widget _deckPage() {
    if (deck == null) return const Center(child: CircularProgressIndicator(color: _gold));
    final cards = (deck!['collection'] as List?) ?? [];
    final spells = (deck!['spells'] as List?) ?? [];
    return Padding(
      padding: const EdgeInsets.fromLTRB(8, 4, 8, 6),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Row(
            children: [
              TextButton(
                onPressed: () => setState(() => deckPane = 'heroes'),
                child: Text('Герои ${selectedCards.length}/5', style: TextStyle(color: deckPane == 'heroes' ? _gold : _muted)),
              ),
              TextButton(
                onPressed: () => setState(() => deckPane = 'spells'),
                child: Text('Заклинания ${selectedSpells.length}/10', style: TextStyle(color: deckPane == 'spells' ? _gold : _muted)),
              ),
              const Spacer(),
              FilledButton(
                onPressed: () => _run(() async {
                  await api.request('/deck', method: 'PUT', body: {
                    'cardIds': selectedCards.toList(),
                    'spellIds': selectedSpells.toList(),
                  });
                  message = 'Колода сохранена.';
                }),
                child: const Text('Сохранить колоду'),
              ),
            ],
          ),
          const SizedBox(height: 4),
          Expanded(child: deckPane == 'spells' ? _spellDeck(spells) : _heroDeck(cards)),
        ],
      ),
    );
  }

  Widget _heroDeck(List cards) {
    return _pagedGrid(
      items: cards,
      page: deckHeroPage,
      onPage: (value) => setState(() => deckHeroPage = value),
      maxColumns: 5,
      minHeight: 132,
      tile: (raw) => _deckHeroTile(Map<String, dynamic>.from(raw as Map)),
    );
  }

  Widget _deckHeroTile(Map<String, dynamic> row) {
    final id = row['playerCardId'] as int;
    final selected = selectedCards.contains(id);
    return InkWell(
      onTap: () {
        setState(() {
          if (selected) {
            selectedCards.remove(id);
          } else if (selectedCards.length < 5) {
            selectedCards.add(id);
          }
        });
      },
      child: Container(
        decoration: BoxDecoration(
          border: Border.all(color: selected ? _gold : _line, width: selected ? 2 : 1),
          borderRadius: BorderRadius.circular(12),
        ),
        child: _heroCard(row),
      ),
    );
  }

  Widget _spellDeck(List spells) {
    return _pagedGrid(
      items: spells,
      page: deckSpellPage,
      onPage: (value) => setState(() => deckSpellPage = value),
      maxColumns: 6,
      minHeight: 78,
      tile: (raw) => _spellTile(Map<String, dynamic>.from(raw as Map), deck: true),
    );
  }

  Widget _spellTile(Map<String, dynamic> row, {required bool deck, bool selected = false, VoidCallback? onTap}) {
    final id = row['playerSpellId'] as int?;
    final chosen = deck ? selectedSpells.contains(id) : selected;
    return InkWell(
      onTap: onTap ?? () {
        if (id == null) return;
        setState(() {
          if (selectedSpells.contains(id)) {
            selectedSpells.remove(id);
          } else if (selectedSpells.length < 10) {
            selectedSpells.add(id);
          }
        });
      },
      child: Container(
        decoration: BoxDecoration(
          color: const Color(0xFF140F18),
          border: Border.all(color: chosen ? _gold : _line, width: chosen ? 2 : 1),
          borderRadius: BorderRadius.circular(10),
        ),
        clipBehavior: Clip.antiAlias,
        child: Stack(
          fit: StackFit.expand,
          children: [
            AssetImageBox(api: api, assetKey: '${row['assetKey'] ?? ''}'),
            Align(
              alignment: Alignment.bottomCenter,
              child: Container(
                width: double.infinity,
                color: const Color(0xC708060C),
                padding: const EdgeInsets.all(4),
                child: Text(
                  '${row['name']} · ${row['manaCost'] ?? 0}',
                  maxLines: 2,
                  overflow: TextOverflow.ellipsis,
                  textAlign: TextAlign.center,
                  style: const TextStyle(fontSize: 11),
                ),
              ),
            ),
          ],
        ),
      ),
    );
  }

  Widget _lobbyPage() {
    if (lobby == null) return const Center(child: CircularProgressIndicator(color: _gold));
    final incoming = (lobby!['incoming'] as List?) ?? [];
    final neighbors = (lobby!['neighbors'] as List?) ?? [];
    final rows = [
      for (final raw in incoming) {'kind': 'incoming', 'row': raw},
      for (final raw in neighbors) {'kind': 'neighbor', 'row': raw},
    ];
    return Padding(
      padding: const EdgeInsets.fromLTRB(12, 8, 12, 6),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          const Text('Бой', style: TextStyle(fontSize: 20, fontWeight: FontWeight.w700)),
          Text('Рейтинг ${lobby!['rating']}. ${lobby!['queued'] == true ? 'Вы в очереди.' : 'Можно искать соперника.'}', style: const TextStyle(color: _muted)),
          const SizedBox(height: 8),
          Wrap(spacing: 8, runSpacing: 8, children: [
            FilledButton(
              onPressed: () => _run(() async {
                final data = await api.request('/lobby/practice', method: 'POST');
                battleId = '${data['publicId']}';
              }),
              child: const Text('Тренировка'),
            ),
            FilledButton(
              onPressed: () => _run(() async {
                final data = await api.request('/lobby/find', method: 'POST');
                if (data['publicId'] != null) battleId = '${data['publicId']}';
              }),
              child: Text(lobby!['queued'] == true ? 'Проверить поиск' : 'Найти соперника'),
            ),
            if (lobby!['queued'] == true)
              OutlinedButton(
                onPressed: () => _run(() async { await api.request('/lobby/leave', method: 'POST'); }),
                child: const Text('Выйти из очереди'),
              ),
          ]),
          const SizedBox(height: 8),
          Expanded(
            child: LayoutBuilder(
              builder: (context, box) {
                const rowH = 44.0;
                final perPage = math.max(1, (box.maxHeight / rowH).floor() - (rows.isNotEmpty && box.maxHeight > 80 ? 1 : 0));
                final pages = math.max(1, (math.max(rows.length, 1) / perPage).ceil());
                final safePage = lobbyPage.clamp(0, pages - 1);
                final shown = rows.skip(safePage * perPage).take(perPage).toList();
                return Column(
                  children: [
                    Expanded(
                      child: rows.isEmpty
                          ? const Align(alignment: Alignment.topLeft, child: Text('Вызовов и соперников рядом нет.', style: TextStyle(color: _muted)))
                          : Column(
                              children: [
                                for (final item in shown)
                                  Builder(builder: (context) {
                                    final row = Map<String, dynamic>.from(item['row'] as Map);
                                    final incomingRow = item['kind'] == 'incoming';
                                    return SizedBox(
                                      height: rowH,
                                      child: Row(
                                        children: [
                                          Expanded(child: Text(incomingRow ? 'Вызов: ${row['username']}' : '${row['username']} · ${row['rating']}', maxLines: 1, overflow: TextOverflow.ellipsis)),
                                          if (incomingRow)
                                            FilledButton(
                                              onPressed: () => _run(() async {
                                                final data = await api.request('/lobby/accept', method: 'POST', body: {'challengerId': row['userId']});
                                                battleId = '${data['publicId']}';
                                              }),
                                              child: const Text('Принять'),
                                            )
                                          else
                                            OutlinedButton(
                                              onPressed: () => _run(() async {
                                                final data = await api.request('/lobby/challenge', method: 'POST', body: {'targetId': row['userId']});
                                                if (data['publicId'] != null) battleId = '${data['publicId']}';
                                              }),
                                              child: const Text('Вызвать'),
                                            ),
                                        ],
                                      ),
                                    );
                                  }),
                              ],
                            ),
                    ),
                    _pager(safePage, pages, (value) => setState(() => lobbyPage = value)),
                  ],
                );
              },
            ),
          ),
        ],
      ),
    );
  }

  Widget _battlePage() {
    final state = battle!;
    final meSide = Map<String, dynamic>.from(state['me'] as Map? ?? {});
    final enemy = Map<String, dynamic>.from(state['enemy'] as Map? ?? {});
    final myBoard = (meSide['board'] as List?) ?? [];
    final enemyBoard = (enemy['board'] as List?) ?? [];
    final spells = (meSide['spellHand'] as List?) ?? [];
    final drop = state['drop'] is Map ? Map<String, dynamic>.from(state['drop'] as Map) : null;
    return Stack(
      key: battleStageKey,
      children: [
        Padding(
          padding: const EdgeInsets.fromLTRB(6, 4, 6, 4),
          child: Column(
            children: [
              Expanded(child: _board(enemyBoard, 'ENEMY')),
              Padding(
                padding: const EdgeInsets.symmetric(vertical: 2),
                child: Row(
                  children: [
                    Text('${state['phase']} · ${(((state['remainingMs'] as num?) ?? 0) / 1000).ceil()} с', style: const TextStyle(fontSize: 12)),
                    const SizedBox(width: 8),
                    Expanded(child: Text(awaitingTarget ? 'Выберите цель' : 'Нажмите свою карту', maxLines: 1, overflow: TextOverflow.ellipsis, style: const TextStyle(color: _muted, fontSize: 12))),
                    if (awaitingTarget || selectedActor != null || selectedAction == 'SPELL')
                      TextButton(onPressed: () => setState(_resetChoice), child: const Text('Отменить')),
                    Text('Манна ${meSide['mana']}/${meSide['maxMana']}', style: const TextStyle(fontSize: 12)),
                    if (state['status'] != 'FINISHED')
                      TextButton(
                        onPressed: () => _run(() async { await api.request('/battles/$battleId/give-up', method: 'POST'); }),
                        child: const Text('Сдаться', style: TextStyle(fontSize: 12)),
                      ),
                    const SizedBox(width: 36),
                  ],
                ),
              ),
              Expanded(child: _board(myBoard, 'ALLY')),
              const SizedBox(height: 4),
              SizedBox(
                height: 40,
                child: Row(
                  children: [
                    if (spells.isNotEmpty)
                      OutlinedButton(
                        onPressed: battleAnimating || state['myTurn'] != true || state['phase'] == 'ROLL' || state['phase'] == 'PURSUIT'
                            ? null
                            : () => setState(() {
                                  spellOpen = true;
                                  skillOpen = false;
                                  inspectedIndex = null;
                                }),
                        child: Text('Заклинания ${spells.length}'),
                      ),
                    const SizedBox(width: 8),
                    Expanded(
                      child: Wrap(spacing: 8, runSpacing: 4, children: [
                if (state['phase'] == 'DEFEND' && state['myTurn'] == true)
                  OutlinedButton(onPressed: () => _defend('SKIP'), child: const Text('Пропустить')),
                if (state['phase'] == 'ROLL' && state['myTurn'] == true)
                  FilledButton(
                    onPressed: _rollDice,
                    child: const Text('Бросить кубики'),
                  ),
                if (state['phase'] == 'PURSUIT' && state['myTurn'] == true) ...[
                  FilledButton(onPressed: () => _run(() async { await api.request('/battles/$battleId/pursuit', method: 'POST', body: {'choice': 'PURSUE'}); }), child: const Text('Преследовать')),
                  OutlinedButton(onPressed: () => _run(() async { await api.request('/battles/$battleId/pursuit', method: 'POST', body: {'choice': 'RELEASE'}); }), child: const Text('Отпустить')),
                ],
                if (state['status'] == 'FINISHED')
                  _dropBar(drop),
                      ]),
                    ),
                  ],
                ),
              ),
            ],
          ),
        ),
        if (leapAsset != null)
          AnimatedPositioned(
            duration: Duration(milliseconds: leapMoving ? 1100 : 0),
            curve: Curves.ease,
            left: leapAt.dx - leapHeight * 0.35,
            top: leapAt.dy,
            height: leapHeight,
            width: leapHeight * 0.7,
            child: IgnorePointer(
              child: AssetImageBox(api: api, assetKey: leapAsset!, fit: BoxFit.contain),
            ),
          ),
        if (diceVisible) _diceStage(state),
        if (skillOpen) _skillOverlay(),
        if (spellOpen) _spellOverlay(),
        Positioned(
          top: 4,
          right: 4,
          child: IconButton(
            tooltip: 'Расы',
            onPressed: _showRaceHint,
            icon: const Icon(Icons.help_outline, color: _gold),
          ),
        ),
      ],
    );
  }

  Widget _diceStage(Map<String, dynamic> state) {
    final source = diceClash ?? (state['lastClash'] is Map ? Map<String, dynamic>.from(state['lastClash'] as Map) : <String, dynamic>{});
    final clash = source;
    final bonus = (clash['attackBonus'] as num?)?.toInt() ?? 0;
    final myRoll = state['phase'] == 'ROLL' && state['myTurn'] == true && state['status'] == 'ACTIVE';
    final canRoll = myRoll && !battleAnimating && !diceRolling;
    final bothRolled = clash['attackRolled'] == true && clash['defendRolled'] == true && !diceRolling;
    final rollLabel = diceRolling
        ? 'Кубики'
        : myRoll
            ? 'Бросить кубики'
            : bothRolled
                ? 'Итог'
                : 'Ждём соперника';
    return Center(
      child: Container(
        padding: const EdgeInsets.fromLTRB(12, 8, 12, 8),
        decoration: BoxDecoration(
          color: const Color(0xE00C0A08),
          border: Border.all(color: const Color(0x73D6B87A)),
          borderRadius: BorderRadius.circular(16),
        ),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            Row(
              mainAxisSize: MainAxisSize.min,
              children: [
                _diceSide('Атака', clash['attackRolled'] == true && !(diceRolling && clash['defendRolled'] != true) ? clash['attackDie1'] : (diceRolling && clash['defendRolled'] != true ? spinDie : null), clash['attackRolled'] == true && !(diceRolling && clash['defendRolled'] != true) ? clash['attackDie2'] : (diceRolling && clash['defendRolled'] != true ? spinDie : null), clash['attackRolled'] == true && !(diceRolling && clash['defendRolled'] != true) ? '${((clash['attackDie1'] as num?) ?? 0) + ((clash['attackDie2'] as num?) ?? 0) + bonus}${bonus > 0 ? ' +$bonus раса' : ''}' : ''),
                Padding(
                  padding: const EdgeInsets.symmetric(horizontal: 10),
                  child: FilledButton(
                    onPressed: canRoll ? _rollDice : null,
                    child: Text(rollLabel),
                  ),
                ),
                _diceSide('Защита', clash['defendRolled'] == true && !diceRolling ? clash['defendDie1'] : (diceRolling && clash['attackRolled'] == true && clash['defendRolled'] != true ? spinDie : null), clash['defendRolled'] == true && !diceRolling ? clash['defendDie2'] : (diceRolling && clash['attackRolled'] == true && clash['defendRolled'] != true ? spinDie : null), clash['defendRolled'] == true && !diceRolling ? '${((clash['defendDie1'] as num?) ?? 0) + ((clash['defendDie2'] as num?) ?? 0)}' : ''),
              ],
            ),
            if ('${clash['summary'] ?? ''}'.isNotEmpty)
              Padding(
                padding: const EdgeInsets.only(top: 4),
                child: Text('${clash['summary']}', style: const TextStyle(fontSize: 12, color: _gold)),
              ),
          ],
        ),
      ),
    );
  }

  Widget _diceSide(String title, dynamic first, dynamic second, String total) {
    Widget die(dynamic value) {
      return Container(
        width: 36,
        height: 36,
        alignment: Alignment.center,
        decoration: BoxDecoration(
          color: value == null ? const Color(0x22FFFFFF) : const Color(0xFFFFF8EA),
          borderRadius: BorderRadius.circular(8),
        ),
        child: Text(value == null ? '·' : '$value', style: TextStyle(color: value == null ? _muted : const Color(0xFF2A1C10), fontWeight: FontWeight.w700)),
      );
    }
    return Column(
      children: [
        Text(title, style: const TextStyle(color: _gold, fontSize: 12)),
        const SizedBox(height: 4),
        Row(children: [die(first), const SizedBox(width: 6), die(second)]),
        Text(total, style: const TextStyle(fontSize: 12)),
      ],
    );
  }

  void _confirmSkill() {
    final meSide = Map<String, dynamic>.from(battle!['me'] as Map? ?? {});
    final board = (meSide['board'] as List?) ?? [];
    final actorIndex = selectedActor ?? 0;
    final actor = actorIndex < board.length ? Map<String, dynamic>.from(board[actorIndex] as Map? ?? {}) : <String, dynamic>{};
    final defend = battle!['phase'] == 'DEFEND';
    final skills = defend ? _defendChoices(actor) : ((actor['skills'] as List?) ?? []);
    final index = inspectedIndex;
    if (index == null || index < 0 || index >= skills.length) return;
    final skill = Map<String, dynamic>.from(skills[index] as Map);
    setState(() {
      selectedSkill = (skill['slot'] as num?)?.toInt();
      selectedAction = '${skill['skillType']}';
      defendMode = skill['defendKey'] as String?;
      skillOpen = false;
      inspectedIndex = null;
      awaitingTarget = true;
    });
  }

  void _confirmSpell() {
    final meSide = Map<String, dynamic>.from(battle!['me'] as Map? ?? {});
    final spells = (meSide['spellHand'] as List?) ?? [];
    final index = inspectedIndex;
    if (index == null || index < 0 || index >= spells.length) return;
    setState(() {
      selectedAction = 'SPELL';
      selectedSkill = index;
      selectedActor = null;
      spellOpen = false;
      inspectedIndex = null;
      awaitingTarget = true;
    });
  }

  Widget _choiceOverlay({required String title, required List<dynamic> cards, required bool spell, required VoidCallback onConfirm}) {
    final inspected = inspectedIndex != null && inspectedIndex! >= 0 && inspectedIndex! < cards.length
        ? Map<String, dynamic>.from(cards[inspectedIndex!] as Map)
        : null;
    return Positioned.fill(
      child: ColoredBox(
        color: const Color(0xF206040A),
        child: Padding(
          padding: const EdgeInsets.fromLTRB(10, 8, 10, 8),
          child: Column(
            children: [
              Text(title, style: const TextStyle(fontWeight: FontWeight.w700, fontSize: 16)),
              const SizedBox(height: 6),
              Expanded(
                child: Row(
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    for (var i = 0; i < cards.length; i++) ...[
                      if (i > 0) const SizedBox(width: 8),
                      Expanded(
                        child: InkWell(
                          onTap: () {
                            if (inspectedIndex == i) {
                              onConfirm();
                            } else {
                              setState(() => inspectedIndex = i);
                            }
                          },
                          child: DecoratedBox(
                            decoration: BoxDecoration(
                              border: Border.all(color: inspectedIndex == i ? _gold : _line, width: inspectedIndex == i ? 3 : 1),
                              borderRadius: BorderRadius.circular(12),
                            ),
                            child: spell
                                ? _spellTile(Map<String, dynamic>.from(cards[i] as Map), deck: false, selected: inspectedIndex == i)
                                : _battleChoiceCard(Map<String, dynamic>.from(cards[i] as Map)),
                          ),
                        ),
                      ),
                    ],
                  ],
                ),
              ),
              const SizedBox(height: 6),
              Text(
                inspected == null
                    ? 'Нажмите карту, чтобы прочитать описание'
                    : '${inspected['name'] ?? ''} · ${inspected['effect'] ?? inspected['brief'] ?? inspected['description'] ?? ''}',
                maxLines: 2,
                overflow: TextOverflow.ellipsis,
                textAlign: TextAlign.center,
                style: const TextStyle(fontSize: 13),
              ),
              Row(
                mainAxisAlignment: MainAxisAlignment.center,
                children: [
                  FilledButton(onPressed: inspected == null ? null : onConfirm, child: const Text('Подтвердить')),
                  const SizedBox(width: 8),
                  OutlinedButton(
                    onPressed: () => setState(() {
                      if (inspectedIndex != null) {
                        inspectedIndex = null;
                      } else {
                        _resetChoice();
                      }
                    }),
                    child: const Text('Отменить'),
                  ),
                ],
              ),
            ],
          ),
        ),
      ),
    );
  }

  Widget _skillOverlay() {
    final meSide = Map<String, dynamic>.from(battle!['me'] as Map? ?? {});
    final board = (meSide['board'] as List?) ?? [];
    final actorIndex = selectedActor ?? 0;
    final actor = actorIndex < board.length ? Map<String, dynamic>.from(board[actorIndex] as Map? ?? {}) : <String, dynamic>{};
    final defend = battle!['phase'] == 'DEFEND';
    final skills = defend ? _defendChoices(actor) : ((actor['skills'] as List?) ?? []);
    return _choiceOverlay(
      title: '${actor['name'] ?? 'Карта'}: ${defend ? 'защита' : 'навыки'}',
      cards: skills,
      spell: false,
      onConfirm: _confirmSkill,
    );
  }

  Widget _spellOverlay() {
    final meSide = Map<String, dynamic>.from(battle!['me'] as Map? ?? {});
    final spells = (meSide['spellHand'] as List?) ?? [];
    return _choiceOverlay(
      title: 'Заклинания',
      cards: spells,
      spell: true,
      onConfirm: _confirmSpell,
    );
  }

  Widget _battleChoiceCard(Map<String, dynamic> skill) {
    return Container(
      padding: const EdgeInsets.all(6),
      decoration: BoxDecoration(color: const Color(0xFF140F18), borderRadius: BorderRadius.circular(10)),
      child: Column(
        children: [
          Expanded(child: AssetImageBox(api: api, assetKey: '${skill['assetKey'] ?? ''}', fit: BoxFit.contain)),
          const SizedBox(height: 4),
          Text('${skill['name'] ?? ''}', maxLines: 1, overflow: TextOverflow.ellipsis, textAlign: TextAlign.center, style: const TextStyle(fontSize: 13, fontWeight: FontWeight.w700)),
          Text('${skill['brief'] ?? skill['effect'] ?? '${skill['manaCost'] ?? 0} манны'}', maxLines: 2, overflow: TextOverflow.ellipsis, textAlign: TextAlign.center, style: const TextStyle(color: _muted, fontSize: 11)),
        ],
      ),
    );
  }

  List<Map<String, dynamic>> _defendChoices(Map<String, dynamic> actor) {
    final rows = <Map<String, dynamic>>[];
    for (final raw in (actor['skills'] as List?) ?? []) {
      final skill = Map<String, dynamic>.from(raw as Map);
      if (skill['skillType'] == 'HEAL') {
        skill['defendKey'] = 'HEAL';
        rows.add(skill);
      }
    }
    rows.add({'slot': 0, 'name': 'Усилить защиту', 'skillType': 'BUFF', 'defendKey': 'BUFF', 'manaCost': 3, 'brief': 'Защита +2 · 3 манны', 'assetKey': actor['assetKey'], 'open': true});
    rows.add({'slot': 0, 'name': 'Встать на защиту', 'skillType': 'PROTECT', 'defendKey': 'PROTECT', 'manaCost': 5, 'brief': 'Принять удар · 5 манны', 'assetKey': actor['assetKey'], 'open': true});
    return rows;
  }

  void _resetChoice() {
    selectedActor = null;
    selectedSkill = null;
    selectedAction = null;
    skillOpen = false;
    spellOpen = false;
    awaitingTarget = false;
    inspectedIndex = null;
    defendMode = null;
  }

  Future<void> _defend(String action) {
    return _run(() async {
      await api.request('/battles/$battleId/defend', method: 'POST', body: {
        'action': action,
        'actorSlot': selectedActor ?? 0,
        'skillSlot': selectedSkill ?? 0,
        'targetSide': 'ALLY',
        'targetSlot': selectedActor ?? 0,
      });
      _resetChoice();
    });
  }

  bool _threatened(String side, int slot) {
    final pending = battle?['pending'];
    if (pending is! Map || pending['hostile'] == false) return false;
    final phase = '${battle?['phase']}';
    if (phase != 'DEFEND' && phase != 'ROLL') return false;
    final targetSide = pending['targetSide'] == 'ALLY' ? 'ALLY' : 'ENEMY';
    return targetSide == side && (pending['targetSlot'] as num?)?.toInt() == slot;
  }

  Widget _board(List board, String side) {
    return DecoratedBox(
      decoration: BoxDecoration(
        borderRadius: BorderRadius.circular(16),
        border: Border.all(color: const Color(0x55D6B87A)),
        gradient: const LinearGradient(
          begin: Alignment.topCenter,
          end: Alignment.bottomCenter,
          colors: [Color(0xFF1A2418), Color(0xFF12180F), Color(0xFF1A2418)],
        ),
      ),
      child: LayoutBuilder(
        builder: (context, box) {
          final count = math.max(board.length, 1);
          const gap = 18.0;
          const inset = 12.0;
          final maxCardW = math.max(48.0, (box.maxWidth - inset * 2 - gap * (count - 1)) / count);
          final cardW = math.min(maxCardW * 0.94, 112.0);
          final cardH = math.min(box.maxHeight - 10, cardW * 1.2);
          final rowW = count * cardW + gap * (count - 1);
          final left0 = (box.maxWidth - rowW) / 2;
          final top = side == 'ENEMY' ? box.maxHeight - cardH - 8 : 8.0;
          final slots = [
            for (var slot = 0; slot < board.length; slot++)
              if (board[slot] is! Map || (board[slot] as Map)['guardingCardId'] == null) slot,
            for (var slot = 0; slot < board.length; slot++)
              if (board[slot] is Map && (board[slot] as Map)['guardingCardId'] != null) slot,
          ];
          return Stack(
            clipBehavior: Clip.none,
            children: [
              for (final slot in slots)
                Positioned(
                  left: left0 + slot * (cardW + gap),
                  top: top,
                  width: cardW,
                  height: cardH,
                  child: _fighterTile(board, side, slot, cardW, gap),
                ),
            ],
          );
        },
      ),
    );
  }

  Widget _fighterTile(List board, String side, int slot, double cardW, double gap) {
        final raw = board[slot];
        if (raw == null) return const SizedBox.shrink();
        final fighter = Map<String, dynamic>.from(raw as Map);
        final hp = (fighter['hp'] as num?)?.toInt() ?? 0;
        final maxHp = (fighter['maxHp'] as num?)?.toInt() ?? 1;
        final key = hp <= 0
            ? (fighter['deadAssetKey'] ?? fighter['assetKey'])
            : (hp * 2 <= maxHp ? (fighter['woundedAssetKey'] ?? fighter['assetKey']) : fighter['assetKey']);
        final guardingId = fighter['guardingCardId'];
        final guardedIndex = guardingId == null
            ? -1
            : board.indexWhere((item) => item is Map && item['playerCardId'] == guardingId);
        final shift = guardedIndex < 0 ? Offset.zero : Offset((guardedIndex - slot) * (cardW + gap), side == 'ALLY' ? -18 : 18);
        final guardKey = '${fighter['playerCardId']}';
        final animateGuard = guardingId != null && !guardMovesDone.contains(guardKey);
        if (guardingId != null) {
          guardMovesDone.add(guardKey);
        } else {
          guardMovesDone.remove(guardKey);
        }
        final cardId = '${fighter['playerCardId']}';
        final cardKey = cardKeys.putIfAbsent(cardId, GlobalKey.new);
        final marked = struckCardId == cardId || _threatened(side, slot);
        final chipW = cardW * 0.2;
        return TweenAnimationBuilder<Offset>(
          tween: Tween(begin: animateGuard ? Offset.zero : shift, end: shift),
          duration: Duration(milliseconds: animateGuard ? 480 : 0),
          curve: Curves.ease,
          builder: (context, offset, child) => Transform.translate(offset: offset, child: child),
          child: KeyedSubtree(
          key: cardKey,
          child: InkWell(
          onTap: () => _playOn(side, slot),
          child: Container(
            decoration: BoxDecoration(
              color: const Color(0xFF140F18),
              border: Border.all(
                color: marked ? const Color(0xFFFF2A2A) : (side == 'ALLY' && selectedActor == slot ? _gold : (guardingId != null ? _gold : _line)),
                width: marked ? 3 : 1,
              ),
              borderRadius: BorderRadius.circular(12),
              boxShadow: marked ? const [BoxShadow(color: Color(0xAAFF1A1A), blurRadius: 10)] : null,
            ),
            clipBehavior: Clip.antiAlias,
            child: Opacity(
              opacity: actingCardId == cardId ? 0.2 : (hp <= 0 ? 0.45 : 1),
              child: Stack(
                fit: StackFit.expand,
                children: [
                  AssetImageBox(api: api, assetKey: '${key ?? ''}'),
                  if (marked) const ColoredBox(color: Color(0x57FF1010)),
                  Align(
                    alignment: Alignment.topCenter,
                    child: Container(
                      width: double.infinity,
                      color: const Color(0x9908060C),
                      padding: const EdgeInsets.symmetric(horizontal: 4, vertical: 2),
                      child: Text('${fighter['name']}', maxLines: 1, overflow: TextOverflow.ellipsis, textAlign: TextAlign.center, style: const TextStyle(fontSize: 10)),
                    ),
                  ),
                  ..._cornerVitals(fighter, chipW),
                  if (fighter['attackMin'] != null)
                    Positioned(
                      left: 18,
                      right: 18,
                      bottom: 16,
                      child: Text(
                        '⚔ ${fighter['attackMin']}–${fighter['attackMax']}',
                        textAlign: TextAlign.center,
                        style: const TextStyle(color: _gold, fontSize: 9, fontWeight: FontWeight.w700, shadows: [Shadow(color: Colors.black, blurRadius: 4)]),
                      ),
                    ),
                  if (marked)
                    const Align(
                      alignment: Alignment.center,
                      child: Text('Под атакой', style: TextStyle(color: Color(0xFFFFD0D0), fontSize: 10, fontWeight: FontWeight.w700, shadows: [Shadow(color: Colors.black, blurRadius: 4)])),
                    ),
                ],
              ),
            ),
          ),
          ),
          ),
        );
  }

  Future<void> _playOn(String side, int slot) async {
    final state = battle!;
    if (battleAnimating || diceRolling) return;
    if (state['myTurn'] != true || state['status'] != 'ACTIVE') return;
    if (selectedAction == 'SPELL' && selectedSkill != null) {
      final meSide = Map<String, dynamic>.from(state['me'] as Map? ?? {});
      final spells = (meSide['spellHand'] as List?) ?? [];
      if (selectedSkill! >= spells.length) return;
      final spell = Map<String, dynamic>.from(spells[selectedSkill!] as Map);
      if (spell['spellType'] == 'HEAL' && side != 'ALLY') return;
      if (spell['spellType'] != 'HEAL' && side != 'ENEMY') return;
      if (_mindAction('${spell['spellType']}') && _holdsMind(state, side, slot)) return;
      await _run(() async {
        await api.request('/battles/$battleId/spell', method: 'POST', body: {
          'handIndex': selectedSkill,
          'targetSide': side,
          'targetSlot': slot,
        });
        _resetChoice();
      });
      return;
    }
    if (!awaitingTarget) {
      if (side != 'ALLY') return;
      if (state['phase'] != 'DECLARE' && state['phase'] != 'DEFEND') return;
      setState(() {
        selectedActor = slot;
        skillOpen = true;
        awaitingTarget = false;
      });
      return;
    }
    final heal = selectedAction == 'HEAL' || defendMode == 'HEAL' || defendMode == 'BUFF' || defendMode == 'PROTECT';
    if (heal && side != 'ALLY') return;
    if (!heal && side != 'ENEMY') return;
    if (_mindAction(selectedAction) && _holdsMind(state, side, slot)) return;
    await _run(() async {
      if (state['phase'] == 'DEFEND') {
        await api.request('/battles/$battleId/defend', method: 'POST', body: {
          'action': defendMode ?? 'HEAL',
          'actorSlot': selectedActor ?? 0,
          'skillSlot': selectedSkill ?? 0,
          'targetSide': 'ALLY',
          'targetSlot': slot,
        });
      } else {
        await api.request('/battles/$battleId/play', method: 'POST', body: {
          'actorSlot': selectedActor ?? 0,
          'action': selectedAction ?? 'ATTACK',
          'skillSlot': selectedSkill ?? 1,
          'targetSide': heal ? 'ALLY' : 'ENEMY',
          'targetSlot': slot,
        });
      }
      _resetChoice();
    });
  }

  bool _mindAction(String? kind) {
    return kind == 'CURSE' || kind == 'WEAKEN' || kind == 'DOT' || kind == 'STUN';
  }

  bool _holdsMind(Map<String, dynamic> state, String side, int slot) {
    if (side != 'ENEMY') return false;
    final enemy = Map<String, dynamic>.from(state['enemy'] as Map? ?? {});
    final board = (enemy['board'] as List?) ?? [];
    if (slot < 0 || slot >= board.length || board[slot] is! Map) return false;
    final card = Map<String, dynamic>.from(board[slot] as Map);
    return ((card['endurance'] as num?) ?? 0) > 0;
  }

  List<Widget> _cornerVitals(Map<String, dynamic> card, double chipW) {
    final hp = (card['hp'] as num?)?.toInt() ?? 0;
    final maxHp = (card['maxHp'] as num?)?.toInt() ?? 1;
    final mana = (card['mana'] as num?)?.toInt() ?? 0;
    final maxMana = (card['maxMana'] as num?)?.toInt() ?? 1;
    final armor = (card['endurance'] as num?)?.toInt() ?? 0;
    final maxArmor = math.max(armor, (card['maxEndurance'] as num?)?.toInt() ?? armor);
    return [
      Positioned(left: 2, bottom: 2, width: chipW, child: _cornerStat('HP', '$hp', hp / math.max(1, maxHp), const Color(0xFFC44545))),
      Positioned(right: 2, bottom: 2, width: chipW, child: _cornerStat('Мана', '$mana', mana / math.max(1, maxMana), const Color(0xFF3D78D8))),
      if (maxArmor > 0) Positioned(left: 2, top: 16, width: chipW, child: _cornerStat('Броня', '$armor', armor / math.max(1, maxArmor), const Color(0xFF8B9098))),
    ];
  }

  Widget _cornerStat(String label, String value, double fill, Color color) {
    return DecoratedBox(
      decoration: BoxDecoration(color: const Color(0xCC08060C), borderRadius: BorderRadius.circular(5), border: Border.all(color: color)),
      child: Padding(
        padding: const EdgeInsets.fromLTRB(2, 1, 2, 2),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            Text(value, maxLines: 1, overflow: TextOverflow.clip, style: TextStyle(color: color, fontSize: 8, height: 1.05, fontWeight: FontWeight.w700)),
            const SizedBox(height: 1),
            ClipRRect(
              borderRadius: BorderRadius.circular(99),
              child: SizedBox(
                height: 3,
                child: Stack(
                  fit: StackFit.expand,
                  children: [
                    const ColoredBox(color: Color(0x33FFFFFF)),
                    FractionallySizedBox(alignment: Alignment.centerLeft, widthFactor: fill.clamp(0, 1), child: ColoredBox(color: color)),
                  ],
                ),
              ),
            ),
          ],
        ),
      ),
    );
  }

  Widget _vitalBars(Map<String, dynamic> card, {required bool battle}) {
    final hp = ((battle ? card['hp'] : card['durability']) as num?)?.toDouble() ?? 0;
    final maxHp = ((battle ? card['maxHp'] : card['durability']) as num?)?.toDouble() ?? 1;
    final mana = ((battle ? card['mana'] : card['startMana']) as num?)?.toDouble() ?? 0;
    final maxMana = ((battle ? card['maxMana'] : card['startMana']) as num?)?.toDouble() ?? 1;
    final armor = ((card['endurance'] as num?) ?? 0).toInt();
    final maxArmor = math.max(armor, ((card['maxEndurance'] as num?) ?? armor).toInt());
    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        _bar('HP ${hp.toInt()}/${maxHp.toInt()}', hp / math.max(1, maxHp), const Color(0xFFC44545), battle),
        _bar('Мана ${mana.toInt()}/${maxMana.toInt()}', mana / math.max(1, maxMana), const Color(0xFF3D78D8), battle),
        if (maxArmor > 0) _bar(battle ? 'Броня $armor/$maxArmor' : 'Броня $armor', armor / math.max(1, maxArmor), const Color(0xFF8B9098), battle),
        if (card['attackMin'] != null)
          Text('⚔ ${card['attackMin']}–${card['attackMax']}', textAlign: TextAlign.center, style: TextStyle(color: _gold, fontSize: battle ? 9 : 10)),
      ],
    );
  }

  Widget _bar(String label, double value, Color color, [bool compact = false]) {
    return Padding(
      padding: EdgeInsets.only(top: compact ? 1 : 2),
      child: ClipRRect(
        borderRadius: BorderRadius.circular(999),
        child: SizedBox(
          height: compact ? 12 : 16,
          child: Stack(
            fit: StackFit.expand,
            children: [
              const ColoredBox(color: Color(0x22FFFFFF)),
              FractionallySizedBox(
                alignment: Alignment.centerLeft,
                widthFactor: value.clamp(0, 1),
                child: ColoredBox(color: color),
              ),
              Center(child: Text(label, style: const TextStyle(fontSize: 10, height: 1, fontWeight: FontWeight.w700, shadows: [Shadow(color: Colors.black, blurRadius: 2)]))),
            ],
          ),
        ),
      ),
    );
  }

  Future<void> _showRaceHint() async {
    raceHint ??= await api.request('/races');
    if (!mounted) return;
    final hint = raceHint ?? {};
    final names = <String, String>{};
    for (final raw in (hint['races'] as List?) ?? []) {
      final race = Map<String, dynamic>.from(raw as Map);
      names['${race['code']}'] = '${race['name']}';
    }
    await showDialog<void>(
      context: context,
      builder: (context) {
        return AlertDialog(
          backgroundColor: _panel,
          title: const Text('Круг рас'),
          content: SizedBox(
            width: 640,
            child: Column(
              mainAxisSize: MainAxisSize.min,
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                SizedBox(
                  height: 280,
                  width: 280,
                  child: CustomPaint(
                    painter: _RacePolygonPainter(hint, names),
                    child: const SizedBox.expand(),
                  ),
                ),
                Text(
                  '${hint['text'] ?? ''} Стрелка идёт от атакующей расы к защищающейся: бонус +${hint['diceBonus'] ?? 2} к броску получает атакующий.',
                  style: const TextStyle(color: _muted),
                ),
              ],
            ),
          ),
          actions: [TextButton(onPressed: () => Navigator.pop(context), child: const Text('Закрыть'))],
        );
      },
    );
  }


  Widget _dropBar(Map<String, dynamic>? drop) {
    final offers = (drop?['offers'] as List?) ?? [];
    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        if (offers.isNotEmpty) ...[
          const Text('Награда', style: TextStyle(fontSize: 18, fontWeight: FontWeight.w700)),
          Wrap(spacing: 8, children: [
            for (var i = 0; i < offers.length; i++)
              FilledButton(
                onPressed: () => _run(() async {
                  await api.request('/battles/$battleId/pick', method: 'POST', body: {'slot': i});
                  _stopBattle();
                  tab = 'collection';
                }),
                child: Text('${(offers[i] as Map)['name'] ?? 'Карта'}'),
              ),
          ]),
          OutlinedButton(
            onPressed: () => _run(() async {
              await api.request('/battles/$battleId/convert', method: 'POST');
              _stopBattle();
              tab = 'collection';
            }),
            child: const Text('Дубль в опыт'),
          ),
        ] else
          FilledButton(
            onPressed: () async {
              _stopBattle();
              setState(() => tab = 'collection');
              await _loadTab();
            },
            child: const Text('На главную'),
          ),
      ],
    );
  }

  Widget _ratingPage() {
    final players = (rating?['players'] as List?) ?? [];
    return Padding(
      padding: const EdgeInsets.fromLTRB(12, 8, 12, 6),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          const Text('Рейтинг', style: TextStyle(fontSize: 20, fontWeight: FontWeight.w700)),
          const SizedBox(height: 8),
          Expanded(
            child: LayoutBuilder(
              builder: (context, box) {
                const columns = 3;
                const rowH = 42.0;
                const gap = 8.0;
                final rowsFit = math.max(1, ((box.maxHeight - 36) / (rowH + gap)).floor());
                final capacity = columns * rowsFit;
                final pages = math.max(1, (math.max(players.length, 1) / capacity).ceil());
                final safePage = ratingPage.clamp(0, pages - 1);
                final shown = players.skip(safePage * capacity).take(capacity).toList();
                return Column(
                  children: [
                    Expanded(
                      child: GridView.builder(
                        physics: const NeverScrollableScrollPhysics(),
                        itemCount: shown.length,
                        gridDelegate: const SliverGridDelegateWithFixedCrossAxisCount(crossAxisCount: columns, childAspectRatio: 4.2, crossAxisSpacing: gap, mainAxisSpacing: gap),
                        itemBuilder: (context, index) {
                          final row = Map<String, dynamic>.from(shown[index] as Map);
                          return Container(
                            padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 6),
                            decoration: BoxDecoration(color: _panel, border: Border.all(color: _line), borderRadius: BorderRadius.circular(10)),
                            child: Text('${row['username']} · ${row['rating']} · ${row['wins']}/${row['losses']}', maxLines: 1, overflow: TextOverflow.ellipsis),
                          );
                        },
                      ),
                    ),
                    _pager(safePage, pages, (value) => setState(() => ratingPage = value)),
                  ],
                );
              },
            ),
          ),
        ],
      ),
    );
  }
}

class _RacePolygonPainter extends CustomPainter {
  _RacePolygonPainter(this.hint, this.names);
  final Map<String, dynamic> hint;
  final Map<String, String> names;

  List<String> _order() {
    final grouped = <String>[];
    for (final raw in (hint['cycles'] as List?) ?? []) {
      if (raw is! List) continue;
      for (final item in raw) {
        final code = '$item';
        if (!grouped.contains(code)) grouped.add(code);
      }
    }
    for (final raw in (hint['races'] as List?) ?? []) {
      final race = Map<String, dynamic>.from(raw as Map);
      final code = '${race['code']}';
      if (!grouped.contains(code)) grouped.add(code);
    }
    return grouped;
  }

  @override
  void paint(Canvas canvas, Size size) {
    final codes = _order();
    if (codes.isEmpty) return;
    final center = Offset(size.width / 2, size.height / 2);
    final radius = math.min(size.width, size.height) * 0.32;
    final points = <String, Offset>{};
    for (var i = 0; i < codes.length; i++) {
      final angle = -math.pi / 2 + (i * 2 * math.pi) / codes.length;
      points[codes[i]] = center + Offset(math.cos(angle) * radius, math.sin(angle) * radius);
    }
    final outline = Path()..addPolygon([for (final code in codes) points[code]!], true);
    canvas.drawPath(outline, Paint()
      ..color = const Color(0xFF6D5A3A)
      ..style = PaintingStyle.stroke
      ..strokeWidth = 2);
    final arrow = Paint()
      ..color = _gold
      ..strokeWidth = 2
      ..style = PaintingStyle.stroke;
    for (final raw in (hint['advantages'] as List?) ?? []) {
      final row = Map<String, dynamic>.from(raw as Map);
      final from = points['${row['attacker']}'];
      final to = points['${row['defender']}'];
      if (from == null || to == null) continue;
      final dir = to - from;
      final length = dir.distance;
      if (length <= 0) continue;
      final unit = dir / length;
      final start = from + unit * 14;
      final end = to - unit * 14;
      canvas.drawLine(start, end, arrow);
      final left = Offset(-unit.dy, unit.dx) * 4;
      final head = Path()
        ..moveTo(end.dx, end.dy)
        ..lineTo(end.dx - unit.dx * 8 + left.dx, end.dy - unit.dy * 8 + left.dy)
        ..lineTo(end.dx - unit.dx * 8 - left.dx, end.dy - unit.dy * 8 - left.dy)
        ..close();
      canvas.drawPath(head, Paint()..color = _gold);
    }
    final fill = Paint()..color = const Color(0xFF2A2118);
    final stroke = Paint()
      ..color = _gold
      ..style = PaintingStyle.stroke
      ..strokeWidth = 2;
    for (var i = 0; i < codes.length; i++) {
      final point = points[codes[i]]!;
      canvas.drawCircle(point, 11, fill);
      canvas.drawCircle(point, 11, stroke);
      final angle = -math.pi / 2 + (i * 2 * math.pi) / codes.length;
      final labelAt = center + Offset(math.cos(angle) * (radius + 28), math.sin(angle) * (radius + 28));
      final painter = TextPainter(
        text: TextSpan(text: names[codes[i]] ?? codes[i], style: const TextStyle(color: _text, fontSize: 10)),
        textDirection: TextDirection.ltr,
      )..layout();
      painter.paint(canvas, labelAt - Offset(painter.width / 2, painter.height / 2));
    }
  }

  @override
  bool shouldRepaint(covariant _RacePolygonPainter oldDelegate) => oldDelegate.hint != hint;
}

class AssetImageBox extends StatefulWidget {
  const AssetImageBox({super.key, required this.api, required this.assetKey, this.height, this.fit = BoxFit.cover});
  final WorldApi api;
  final String assetKey;
  final double? height;
  final BoxFit fit;

  @override
  State<AssetImageBox> createState() => _AssetImageBoxState();
}

class _AssetImageBoxState extends State<AssetImageBox> {
  String path = '';

  @override
  void initState() {
    super.initState();
    _load();
  }

  @override
  void didUpdateWidget(covariant AssetImageBox oldWidget) {
    super.didUpdateWidget(oldWidget);
    if (oldWidget.assetKey != widget.assetKey) _load();
  }

  Future<void> _load() async {
    final next = await widget.api.assetPath(widget.assetKey);
    if (mounted) setState(() => path = next);
  }

  @override
  Widget build(BuildContext context) {
    final image = path.isEmpty
        ? const ColoredBox(color: Color(0xFF0B0810))
        : Image.file(File(path), fit: widget.fit, alignment: widget.fit == BoxFit.contain ? Alignment.bottomCenter : Alignment.topCenter, width: double.infinity, height: widget.height ?? double.infinity);
    if (widget.height != null) {
      return SizedBox(height: widget.height, width: double.infinity, child: image);
    }
    return image;
  }
}
