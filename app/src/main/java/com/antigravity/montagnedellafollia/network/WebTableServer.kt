package com.antigravity.montagnedellafollia.network

import android.content.Context
import com.antigravity.montagnedellafollia.R
import com.antigravity.montagnedellafollia.engine.GameEngine
import com.antigravity.montagnedellafollia.model.GameState
import kotlinx.coroutines.*
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedInputStream
import java.io.ByteArrayOutputStream
import java.io.OutputStream
import java.net.ServerSocket
import java.net.Socket
import java.net.URLDecoder

class WebTableServer(
    private val context: Context,
    private val getLobbyPlayers: () -> List<String>,
    private val onJoinPlayer: (String) -> String,
    private val getCurrentState: () -> GameState?,
    private val getCurrentStateJson: () -> String?,
    private val onAction: (JSONObject) -> Unit
) {
    companion object {
        const val WEB_PORT = 8080
    }

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private var serverSocket: ServerSocket? = null
    private var boardBytesCache: ByteArray? = null

    fun start(): Int {
        stop()
        val server = ServerSocket(WEB_PORT)
        serverSocket = server
        scope.launch {
            while (!server.isClosed) {
                try {
                    val client = server.accept()
                    launch { handleClient(client) }
                } catch (_: Exception) {
                    break
                }
            }
        }
        return server.localPort
    }

    fun stop() {
        try { serverSocket?.close() } catch (_: Exception) {}
        serverSocket = null
    }

    private fun getBoardBytes(): ByteArray {
        boardBytesCache?.let { return it }
        val bytes = context.resources.openRawResource(R.drawable.board_mountain).use { it.readBytes() }
        boardBytesCache = bytes
        return bytes
    }

    private fun handleClient(socket: Socket) {
        socket.use { s ->
            s.soTimeout = 10000
            val input = BufferedInputStream(s.getInputStream())
            val out = s.getOutputStream()
            val headerLines = mutableListOf<String>()
            val lineBuf = ByteArrayOutputStream()
            while (true) {
                val b = input.read()
                if (b == -1) break
                if (b == '\n'.code) {
                    val line = lineBuf.toString("UTF-8").trimEnd('\r')
                    lineBuf.reset()
                    if (line.isEmpty()) break
                    headerLines.add(line)
                } else {
                    lineBuf.write(b)
                }
            }
            if (headerLines.isEmpty()) return
            val parts = headerLines.first().split(" ")
            if (parts.size < 2) return
            val method = parts[0]
            val fullPath = parts[1]
            val path = fullPath.substringBefore("?")
            val contentLength = headerLines.firstOrNull {
                it.startsWith("Content-Length:", ignoreCase = true)
            }?.substringAfter(":")?.trim()?.toIntOrNull() ?: 0

            val body = if (contentLength > 0) {
                val buf = ByteArray(contentLength)
                var read = 0
                while (read < contentLength) {
                    val n = input.read(buf, read, contentLength - read)
                    if (n <= 0) break
                    read += n
                }
                String(buf, 0, read, Charsets.UTF_8)
            } else ""

            when {
                method == "GET" && path == "/" -> sendResponse(out, "200 OK", "text/html; charset=utf-8", WEB_APP_HTML.toByteArray(Charsets.UTF_8))
                method == "GET" && path == "/api/board.jpg" -> sendResponse(out, "200 OK", "image/jpeg", getBoardBytes())
                method == "GET" && path == "/api/state" -> {
                    val state = getCurrentState()
                    val stateJson = getCurrentStateJson()
                    val resp = JSONObject().apply {
                        put("lobbyPlayers", JSONArray(getLobbyPlayers()))
                        put("started", state != null)
                        if (state != null && stateJson != null) {
                            put("state", JSONObject(stateJson))
                            put("availableMoves", JSONArray(GameEngine.getAvailableMoves(state).map { it.id }))
                        }
                    }.toString()
                    sendResponse(out, "200 OK", "application/json; charset=utf-8", resp.toByteArray(Charsets.UTF_8))
                }
                method == "POST" && path == "/api/join" -> {
                    val obj = JSONObject(body)
                    val requestedName = URLDecoder.decode(obj.optString("name", "Esploratore"), "UTF-8").trim().ifBlank { "Esploratore" }
                    val assigned = onJoinPlayer(requestedName)
                    val resp = JSONObject().apply { put("assignedName", assigned) }.toString()
                    sendResponse(out, "200 OK", "application/json; charset=utf-8", resp.toByteArray(Charsets.UTF_8))
                }
                method == "POST" && path == "/api/action" -> {
                    val obj = JSONObject(body)
                    onAction(obj)
                    sendResponse(out, "200 OK", "application/json; charset=utf-8", """{"ok":true}""".toByteArray(Charsets.UTF_8))
                }
                else -> sendResponse(out, "404 Not Found", "text/plain", "Not Found".toByteArray())
            }
        }
    }

    private fun sendResponse(out: OutputStream, status: String, contentType: String, body: ByteArray) {
        val headers = "HTTP/1.1 $status\r\n" +
            "Content-Type: $contentType\r\n" +
            "Content-Length: ${body.size}\r\n" +
            "Cache-Control: no-store\r\n" +
            "Connection: close\r\n\r\n"
        out.write(headers.toByteArray(Charsets.US_ASCII))
        out.write(body)
        out.flush()
    }
}

private const val WEB_APP_HTML = """<!DOCTYPE html>
<html lang="it">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=3.0">
<title>Le Montagne della Follia</title>
<style>
  :root {
    --bg: #07131d; --card: #112232; --slate: #182e42; --gold: #e0b354;
    --cyan: #4dd0e1; --ice: #eaf4fb; --muted: #8ea6b8; --red: #e55353;
    --green: #66bb6a; --purple: #ba68c8; --yellow: #ffd54f; --blue: #42a5f5;
  }
  * { box-sizing: border-box; font-family: system-ui, -apple-system, sans-serif; }
  body { margin: 0; background: var(--bg); color: var(--ice); padding: 10px; }
  .wrap { max-width: 720px; margin: 0 auto; display: flex; flex-direction: column; gap: 10px; }
  .card { background: var(--card); border: 1px solid rgba(77,208,225,0.28); border-radius: 12px; padding: 12px; }
  .gold-border { border-color: rgba(224,179,84,0.55); }
  h1, h2, h3 { margin: 0 0 6px 0; }
  .muted { color: var(--muted); font-size: 13px; }
  .gold { color: var(--gold); }
  .cyan { color: var(--cyan); }
  input { width: 100%; padding: 12px; border-radius: 10px; border: 1px solid var(--cyan); background: var(--bg); color: var(--ice); font-size: 16px; margin-bottom: 10px; }
  button { border: none; border-radius: 10px; padding: 10px 14px; font-weight: 700; font-size: 14px; cursor: pointer; }
  .btn-primary { background: var(--cyan); color: #05131d; width: 100%; }
  .btn-gold { background: var(--gold); color: #05131d; }
  .btn-red { background: var(--red); color: #fff; }
  .btn-slate { background: var(--slate); color: var(--ice); border: 1px solid rgba(255,255,255,0.18); }
  .row { display: flex; gap: 8px; flex-wrap: wrap; align-items: center; }
  .between { justify-content: space-between; }
  .guide { background: rgba(224,179,84,0.14); border: 1px solid rgba(224,179,84,0.5); border-radius: 10px; padding: 10px; }
  .board-tools { display: flex; justify-content: space-between; align-items: center; margin-bottom: 6px; }
  .board-viewport { position: relative; width: 100%; aspect-ratio: 1/1; overflow: auto; border-radius: 12px; border: 1.5px solid var(--gold); background: #050b12; }
  .board-inner { position: relative; width: 100%; height: 100%; transform-origin: top left; }
  .board-inner img { width: 100%; height: 100%; display: block; object-fit: fill; }
  .node { position: absolute; transform: translate(-50%, -50%); border-radius: 50%; display: flex; align-items: center; justify-content: center; font-weight: 900; }
  .node-plane { width: 32px; height: 32px; background: var(--gold); color: #07131d; border: 2px solid #fff; z-index: 3; }
  .node-move { width: 28px; height: 28px; background: rgba(77,208,225,0.9); color: #07131d; border: 2px solid #fff; cursor: pointer; z-index: 2; }
  .node-tile { width: 18px; height: 18px; background: rgba(255,255,255,0.22); border: 1px solid rgba(255,255,255,0.7); }
  .node-empty { width: 14px; height: 14px; background: rgba(0,0,0,0.45); border: 1px solid rgba(255,255,255,0.25); }
  .hand { display: flex; gap: 8px; overflow-x: auto; padding-bottom: 6px; }
  .eq-card { min-width: 92px; height: 124px; border-radius: 10px; border: 2px solid var(--cyan); background: #162b3d; padding: 8px; display: flex; flex-direction: column; justify-content: space-between; text-align: center; cursor: pointer; }
  .eq-card.disabled { opacity: 0.45; cursor: not-allowed; }
  .eq-val { font-size: 24px; font-weight: 900; }
  .timer-bar { height: 8px; border-radius: 4px; background: #182e42; overflow: hidden; margin-top: 6px; }
  .timer-fill { height: 100%; background: var(--cyan); transition: width 0.3s; }
  .madness-box { border-radius: 10px; padding: 10px; border: 1px solid var(--yellow); background: rgba(255,213,79,0.12); cursor: pointer; }
  .fullscreen { position: fixed; inset: 0; z-index: 999; background: #050b12; padding: 10px; display: flex; flex-direction: column; }
  .fullscreen .board-viewport { flex: 1; aspect-ratio: auto; }
</style>
</head>
<body>
<div class="wrap" id="app"></div>
<script>
let myName = localStorage.getItem('mom_name') || '';
let isTable = new URLSearchParams(location.search).get('table') === '1';
let joined = !!myName || isTable;
let showMadness = true;
let boardZoom = 1;
let boardFs = false;
let lastData = null;

async function post(url, body) {
  await fetch(url, { method: 'POST', headers: {'Content-Type':'application/json'}, body: JSON.stringify(body) });
  poll();
}

async function joinAsPlayer() {
  const inp = document.getElementById('nameInput');
  const name = (inp.value || 'Esploratore').trim();
  const r = await fetch('/api/join', { method:'POST', headers:{'Content-Type':'application/json'}, body: JSON.stringify({name}) });
  const j = await r.json();
  myName = j.assignedName;
  localStorage.setItem('mom_name', myName);
  isTable = false;
  joined = true;
  poll();
}

function openTable() {
  isTable = true;
  joined = true;
  poll();
}

function suitColor(t, arcane, injury) {
  if (injury) return '#e55353';
  if (arcane) return '#ba68c8';
  return ({CRATE:'#e55353', PICKAXE:'#ffd54f', PISTOL:'#66bb6a', BOOK:'#42a5f5'})[t] || '#eaf4fb';
}
function suitLabel(t, arcane, injury) {
  if (injury) return 'FERITA';
  if (arcane) return 'ARCANO';
  return ({CRATE:'Casse', PICKAXE:'Picconi', PISTOL:'Pistole', BOOK:'Libri'})[t] || '';
}

function renderBoard(s, availableMoves, canMove, researchMode) {
  const cls = boardFs ? 'fullscreen' : '';
  const nodesHtml = (s.boardNodes || []).map(n => {
    const isPlane = n.id === s.airplaneNodeId;
    const movable = (canMove && availableMoves.includes(n.id)) || (researchMode && n.tile);
    const c = isPlane ? 'node-plane' : movable ? 'node-move' : n.tile ? 'node-tile' : 'node-empty';
    const click = movable ? `onclick="act(${researchMode ? `'CLAIM_REWARD',{researchNodeId:'${n.id}'}` : `'MOVE',{nodeId:'${n.id}'}`})"` : '';
    const txt = isPlane ? '✈' : (researchMode && n.tile) ? '?' : '';
    return `<div class="node ${c}" style="left:${n.col*100}%;top:${n.row*100}%;" ${click}>${txt}</div>`;
  }).join('');
  return `
  <div class="${cls}">
    <div class="board-tools">
      <span class="muted">Plancia (${Math.round(boardZoom*100)}%)</span>
      <div class="row">
        <button class="btn-slate" onclick="boardZoom=Math.max(1,boardZoom-0.5);render(lastData)">-</button>
        <button class="btn-slate" onclick="boardZoom=Math.min(3,boardZoom+0.5);render(lastData)">+</button>
        <button class="btn-slate" onclick="boardFs=!boardFs;render(lastData)">${boardFs?'Chiudi':'Schermo Intero'}</button>
      </div>
    </div>
    <div class="board-viewport">
      <div class="board-inner" style="width:${boardZoom*100}%;height:${boardZoom*100}%;">
        <img src="/api/board.jpg" alt="Plancia">
        ${nodesHtml}
      </div>
    </div>
  </div>`;
}

function act(action, extra) {
  post('/api/action', Object.assign({action}, extra || {}));
}

function render(data) {
  if (!data) return;
  const app = document.getElementById('app');
  if (!joined) {
    app.innerHTML = `
      <div class="card gold-border">
        <h2 class="gold">LE MONTAGNE DELLA FOLLIA</h2>
        <p class="muted">Gioca dal browser senza scaricare l'app!</p>
        <input id="nameInput" placeholder="Il tuo nome..." value="${myName}">
        <button class="btn-primary" onclick="joinAsPlayer()">Entra come Giocatore</button>
        <div style="height:8px"></div>
        <button class="btn-slate" style="width:100%" onclick="openTable()">Apri come Tavolo Centrale (Plancia)</button>
      </div>`;
    return;
  }
  if (!data.started) {
    app.innerHTML = `
      <div class="card gold-border">
        <h2 class="gold">In attesa dell'Host...</h2>
        <p class="muted">Giocatori connessi: <b>${data.lobbyPlayers.join(', ')}</b></p>
        <button class="btn-slate" onclick="localStorage.removeItem('mom_name');joined=false;render(lastData)">Cambia nome</button>
      </div>`;
    return;
  }

  const s = data.state;
  const leader = s.players[s.leaderIndex];
  const me = isTable ? null : (s.players.find(p => p.name === myName) || s.players[0]);
  const isLeader = me && leader && me.id === leader.id;
  const researchMode = s.phase === 'RESOLUTION' && !s.resolution.rewardClaimed && s.activeTile && s.activeTile.reward === 'RESEARCH';

  let guide = '';
  if (!isTable) {
    if (s.phase === 'MOVEMENT') guide = isLeader ? 'Tocca una casella azzurra sulla plancia per spostare l\\'aereo.' : `Attendi che ${leader.name} sposti l\\'aereo.`;
    else if (s.phase === 'ENCOUNTER') guide = s.silenceBrokenBySled ? 'SILENZIO ASSOLUTO! Tocca le carte in mano da posare sulla slitta.' : 'Parlate per 30s (recitando la Follia!) e accordatevi. Appena qualcuno posa una carta, scatta il silenzio!';
    else if (s.phase === 'RESOLUTION') guide = isLeader ? 'Risolvi la Ricompensa (se raggiunta) e gli eventuali Fallimenti.' : `${leader.name} sta risolvendo l\\'incontro.`;
    else if (s.phase === 'DRAW_CARDS') guide = isLeader ? 'Distribuisci le carte dal mazzo per riportare tutti al limite.' : 'Il Leader sta distribuendo le nuove carte.';
    else if (s.phase === 'REST') guide = isLeader ? 'Scegli se passare al turno successivo o Riposare.' : 'Il Leader sta decidendo se riposare.';
  }

  let html = `
    <div class="card">
      <div class="row between">
        <div>
          <div class="cyan" style="font-size:12px;font-weight:700">TURNO ${s.turnNumber} • ${s.phase}</div>
          <div class="gold" style="font-weight:800">Leader: ${leader ? leader.name : '-'}</div>
        </div>
        <div class="muted" style="text-align:right">
          Gettoni: <b class="gold">${s.leadershipOnSled}</b> (Sc:${s.leadershipDiscarded} Box:${s.leadershipInBox})<br>
          Reliquie ${s.players.reduce((a,p)=>a+p.relics.length,0)} | Mazzo ${s.materialDeck.length}
        </div>
      </div>
    </div>`;

  if (guide) html += `<div class="guide"><b class="gold">COSA DEVI FARE ORA</b><div style="font-size:13px;margin-top:3px">${guide}</div></div>`;
  html += renderBoard(s, data.availableMoves || [], s.phase === 'MOVEMENT' && isLeader, isLeader && researchMode);

  if (s.phase === 'ENCOUNTER') {
    const pct = Math.max(0, Math.min(100, (s.timerSecondsLeft / 30) * 100));
    html += `
      <div class="card" style="border-color:${s.silenceBrokenBySled?'var(--red)':'var(--cyan)'}">
        <div class="row between">
          <b>${s.silenceBrokenBySled ? 'SILENZIO ASSOLUTO!' : 'CLESSIDRA IN CORSO'}</b>
          <b style="font-size:20px">${s.timerSecondsLeft}s</b>
        </div>
        <div class="timer-bar"><div class="timer-fill" style="width:${pct}%;background:${s.silenceBrokenBySled?'var(--red)':'var(--cyan)'}"></div></div>
      </div>`;
  }

  if (isLeader && s.activeTile && (s.phase === 'ENCOUNTER' || s.phase === 'RESOLUTION')) {
    const t = s.activeTile;
    html += `
      <div class="card gold-border">
        <div class="gold" style="font-weight:800">${t.title}</div>
        <div>1) ${suitLabel(t.req1.type)}: <b>${t.req1.min===t.req1.max?t.req1.min:t.req1.min+'-'+t.req1.max}</b></div>
        <div>2) ${suitLabel(t.req2.type)}: <b>${t.req2.min===t.req2.max?t.req2.min:t.req2.min+'-'+t.req2.max}</b></div>
        <div class="cyan" style="font-size:12px">Ricompensa: ${t.reward}</div>
      </div>`;
  }

  if (isLeader && s.phase === 'ENCOUNTER') {
    html += `<div class="row"><button class="btn-slate" onclick="act('RESTART_TIMER')">Rigira Clessidra (-1 Gettone)</button><button class="btn-gold" onclick="act('FINISH_ENCOUNTER')">Vai a Risoluzione</button></div>`;
  }
  if (isLeader && s.phase === 'RESOLUTION') {
    const r = s.resolution;
    let resBtns = '';
    if ((r.req1Met || r.req2Met) && !r.rewardClaimed) {
      if (s.activeTile && s.activeTile.reward === 'RELIC') {
        resBtns += `<div class="muted">Assegna Reliquia a:</div><div class="row">` + s.players.map(p=>`<button class="btn-gold" onclick="act('CLAIM_REWARD',{targetPlayerId:'${p.id}'})">${p.name}</button>`).join('') + `</div>`;
      } else if (!researchMode) {
        resBtns += `<button class="btn-gold" onclick="act('CLAIM_REWARD')">Riscatta Ricompensa</button>`;
      }
    }
    if (r.failuresRemaining > 0) {
      resBtns += `<div class="muted" style="margin-top:6px">Fallimenti rimasti: ${r.failuresRemaining}</div><div class="row">` +
        s.players.filter(p=>!p.madness || p.madness.level < 3).map(p=>`<button class="btn-slate" onclick="act('FAIL_MADNESS',{targetPlayerId:'${p.id}'})">Follia a ${p.name}</button>`).join('') +
        `<button class="btn-red" onclick="act('ROLL_DIE',{isReroll:false})">Tira Dado Penalità</button></div>`;
    }
    if (r.lastDieMessage) {
      resBtns += `<div class="card" style="margin-top:6px;border-color:var(--red)"><b>${r.lastDieMessage}</b><div class="row" style="margin-top:6px"><button class="btn-gold" onclick="act('CONFIRM_DIE')">Conferma</button><button class="btn-slate" onclick="act('ROLL_DIE',{isReroll:true})">Ritira (-1 Gettone)</button></div></div>`;
    }
    if (r.failuresRemaining === 0 && (r.rewardClaimed || (!r.req1Met && !r.req2Met)) && !r.lastDieMessage) {
      resBtns += `<button class="btn-primary" onclick="act('FINISH_RESOLUTION')">Vai a Fase 4: Pesca</button>`;
    }
    html += `<div class="card">${resBtns}</div>`;
  }
  if (isLeader && s.phase === 'DRAW_CARDS') {
    html += `<div class="card"><button class="btn-primary" onclick="act('FINISH_DRAW')">Distribuisci Carte e Continua</button></div>`;
  }
  if (isLeader && s.phase === 'REST') {
    html += `<div class="card row"><button class="btn-slate" onclick="act('REST_AND_END',{doRest:true})">Riposa (-1 Gettone Box)</button><button class="btn-primary" onclick="act('REST_AND_END',{doRest:false})">Passa Turno</button></div>`;
  }

  if (me && s.phase !== 'GAME_OVER') {
    const mHtml = me.madness ? `
      <div class="madness-box" onclick="showMadness=!showMadness;render(lastData)">
        <div class="row between"><b>LA TUA FOLLIA • LIV. ${me.madness.level}</b><span class="muted">${showMadness?'Tocca per nascondere':'Tocca per mostrare'}</span></div>
        ${showMadness ? `<div style="margin-top:4px"><b>${me.madness.title}</b><div style="font-size:13px">${me.madness.instruction}</div></div>` : ''}
      </div>` : `<div class="muted">Nessuna Follia attiva: sei ancora lucido.</div>`;

    const handHtml = me.hand.map(c => {
      const col = suitColor(c.type, c.isArcane, c.isInjury);
      const canPlay = s.phase === 'ENCOUNTER';
      return `<div class="eq-card ${canPlay?'':'disabled'}" style="border-color:${col}" ${canPlay?`onclick="act('PLAY_CARD',{playerId:'${me.id}',cardId:'${c.id}'})"`:''}>
        <div class="eq-val" style="color:${col}">${c.isInjury?0:c.value}</div>
        <div style="font-size:11px;font-weight:700">${c.name}</div>
        <div style="font-size:10px;color:${col};font-weight:800">${suitLabel(c.type,c.isArcane,c.isInjury)}</div>
      </div>`;
    }).join('');

    html += `
      <div class="card">
        <div class="row between"><b>${me.name} (${me.characterName})</b><span class="muted">Reliquie: ${me.relics.length}</span></div>
        <div style="margin:8px 0">${mHtml}</div>
        <div class="gold" style="font-size:13px;font-weight:700;margin-bottom:6px">La tua Mano (${me.hand.length}):</div>
        <div class="hand">${handHtml}</div>
      </div>`;
  }

  if (isTable) {
    html += `<div class="card"><div class="gold" style="font-weight:800;margin-bottom:6px">SLITTA: ${s.sledCards.length} carte posate</div><div class="row">` +
      s.players.map(p=>`<div class="card" style="flex:1;min-width:140px"><b>${p.name}</b><div class="muted">Carte: ${p.hand.length} • Reliquie: ${p.relics.length}</div><div>${p.madness?'Follia Liv.'+p.madness.level:'Lucido'}</div></div>`).join('') +
      `</div></div>`;
  }

  app.innerHTML = html;
}

async function poll() {
  try {
    const r = await fetch('/api/state');
    lastData = await r.json();
    render(lastData);
  } catch (e) {}
}
poll();
setInterval(poll, 750);
</script>
</body>
</html>"""
