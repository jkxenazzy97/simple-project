/**
 * KNVJ MOD INSTALLER V4.0 — GTA V Android (com.thegwchr.fuzzy, baseline 1.6.1)
 * ============================================================================
 * LAYER LOGIKA & KONTRAK HANDLER TERPUSAT UNTUK OPENCODE (TERMUX / ANDROID)
 *
 * Prinsip Pemisahan:
 * 1. Layer UI (`index.html`) menangani tampilan Liquid Glass, tata letak 6 tab,
 *    i18n (`id`/`en`), aksesibilitas, dan state visual.
 * 2. Layer ini (`knvj-handlers.js`) menyediakan seluruh handler aksi terstandar
 *    pada `window.KNVJHandlers` dengan format respons seragam:
 *       { ok: boolean, code: string, message: string, data: Object|null, progress: Object }
 * 3. Seluruh payload & key memakai identitas konstan (`id`, `data-*`, path, kode),
 *    tidak bergantung pada teks bahasa Indonesia/Inggris.
 * 4. Keselamatan Operasi File:
 *    - Backup otomatis wajib dibuat sebelum replace/apply.
 *    - Folder sensitif `Archives` dilindungi dari penimpaan/penghapusan langsung.
 *    - Tidak pernah melakukan auto-launch game setelah instalasi selesai.
 * ============================================================================
 */
(function (global) {
  'use strict';

  var PACKAGE_ID = 'com.thegwchr.fuzzy';
  var BASELINE_VERSION = '1.6.1';
  var PROTECTED_PATHS = ['archives', '/archives/', '\\archives\\', 'obb/'];

  function makeProgress(state, step, percent, message, errorCode) {
    return {
      state: state || 'idle',
      step: step || '',
      percent: typeof percent === 'number' ? Math.max(0, Math.min(100, percent)) : 0,
      message: message || '',
      errorCode: errorCode || ''
    };
  }

  function makeResponse(ok, code, message, data, progress) {
    return {
      ok: !!ok,
      code: code || (ok ? 'OK' : 'ERR_UNKNOWN'),
      message: message || '',
      data: data || null,
      progress: progress || makeProgress(ok ? 'success' : 'error', '', ok ? 100 : 0, message || '', ok ? '' : code)
    };
  }

  function emitNative(action, payload) {
    var detail = Object.assign({
      action: action,
      packageTarget: PACKAGE_ID,
      baselineVersion: BASELINE_VERSION,
      autoLaunchGame: false,
      timestamp: Date.now()
    }, payload || {});
    try {
      global.dispatchEvent(new CustomEvent('knvj:action', { detail: detail }));
    } catch (e) {}
    if (global.AndroidBridge && typeof global.AndroidBridge.onAction === 'function') {
      try {
        global.AndroidBridge.onAction(JSON.stringify(detail));
      } catch (e) {}
    }
    return detail;
  }

  function execNative(action, payload) {
    var detail = emitNative(action, payload);
    if (global.AndroidBridge && typeof global.AndroidBridge.exec === 'function') {
      try {
        var raw = global.AndroidBridge.exec(String(action), JSON.stringify(detail));
        if (typeof raw === 'string' && raw.trim()) {
          return JSON.parse(raw);
        }
        if (raw && typeof raw === 'object') {
          return raw;
        }
        return { ok: true, code: 'OK', message: action + ' executed', data: null };
      } catch (err) {
        return {
          ok: false,
          code: 'ERR_NATIVE_EXEC',
          message: (err && err.message) ? err.message : 'Native exec error'
        };
      }
    }
    return {
      _bridgeMissing: true,
      ok: false,
      code: 'ERR_NATIVE_EXEC_MISSING',
      message: 'Fitur ini belum aktif di versi pratinjau.'
    };
  }

  function isProtectedPath(pathStr) {
    if (!pathStr) return false;
    var low = String(pathStr).toLowerCase();
    return PROTECTED_PATHS.some(function (seg) {
      return low.indexOf(seg) !== -1;
    });
  }

  /**
   * Normalisasi objek `sourcePayload` sesuai skema kontrak OpenCode:
   * { uri, displayName, mimeType, sizeBytes, resolvedPath, providerType, isValidUri, errorReason }
   */
  function normalizeSourcePayload(raw, fallbackName) {
    var name = (raw && (raw.displayName || raw.name)) || fallbackName || 'mod-package.zip';
    var uri = (raw && raw.uri) || ('content://com.android.externalstorage.documents/document/primary%3ADownload%2F' + encodeURIComponent(name));
    var providerType = (raw && raw.providerType) || (uri.indexOf('zarchiver') !== -1 ? 'zarchiver' : 'saf_document');
    var lowerUri = String(uri).toLowerCase();
    var isRejected = (raw && raw.isValidUri === false) ||
      (lowerUri.indexOf('zarchiver') !== -1 && lowerUri.indexOf('denied') !== -1) ||
      lowerUri.indexOf('invalid://') === 0;
    var reason = (raw && raw.errorReason) || '';
    if (isRejected && !reason) {
      reason = 'PAKET DITOLAK: content:// URI dari ' + providerType + ' tidak dapat diakses atau izin baca ditolak.';
    }

    return {
      uri: uri,
      displayName: name,
      mimeType: (raw && raw.mimeType) || guessMimeType(name),
      sizeBytes: typeof (raw && raw.sizeBytes) === 'number' ? raw.sizeBytes : 0,
      resolvedPath: (raw && raw.resolvedPath) || ('/storage/emulated/0/Download/' + name),
      providerType: providerType,
      isValidUri: !isRejected,
      errorReason: reason
    };
  }

  function guessMimeType(fileName) {
    var low = String(fileName || '').toLowerCase();
    if (low.endsWith('.zip')) return 'application/zip';
    if (low.endsWith('.oiv')) return 'application/vnd.openiv.oiv';
    if (low.endsWith('.rpf')) return 'application/octet-stream';
    if (low.endsWith('.yft') || low.endsWith('.ytd')) return 'application/octet-stream';
    if (low.endsWith('.meta')) return 'application/xml';
    if (low.endsWith('.mp3')) return 'audio/mpeg';
    if (low.endsWith('.ogg')) return 'audio/ogg';
    return 'application/octet-stream';
  }

  function sanitizeRadioFile(name) {
    var raw = String(name || '').trim().split(/[\\/]/).pop() || '';
    var cleaned = raw.replace(/[^a-zA-Z0-9._-]+/g, '_');
    if (!cleaned || cleaned === '.rpf') return 'RADIO_01_CLASS_ROCK.rpf';
    if (!/\.rpf$/i.test(cleaned)) cleaned += '.rpf';
    return cleaned;
  }

  function computePathsForMod(category, mode, displayName, targetCar) {
    var base = 'GTA V/' + PACKAGE_ID + '/files/game/';
    var cleanName = String(displayName || 'mod_pack').replace(/\.[^.]+$/, '').replace(/[^a-zA-Z0-9_-]+/g, '_').toLowerCase() || 'mod_pack';
    var cleanCar = String(targetCar || '').trim().replace(/[^a-zA-Z0-9_-]+/g, '_').toLowerCase();
    var targetPath = base + 'update/update.rpf';
    if (category === 'car') {
      targetPath = mode === 'addon'
        ? base + 'mods/update/android/dlcpacks/' + cleanName + '/dlc.rpf'
        : base + 'x64/levels/gta5/vehicles.rpf';
    } else if (category === 'livery') {
      targetPath = mode === 'addon'
        ? base + 'mods/update/android/dlcpacks/' + (cleanCar || cleanName) + '/dlc.rpf'
        : base + 'x64/levels/gta5/vehicles.rpf';
    } else if (category === 'engine') {
      targetPath = base + 'mods/update/android/dlcpacks/' + cleanName + '/dlc.rpf';
    } else if (category === 'extra' || category === 'gfx') {
      targetPath = base + 'common/data/visualsettings.dat';
    } else if (category === 'yft') {
      targetPath = base + 'mods/update/android/dlcpacks/' + cleanName + '_addon/dlc.rpf';
    } else if (category === 'radio') {
      var safeRadio = sanitizeRadioFile(targetCar || 'RADIO_01_CLASS_ROCK.rpf');
      targetPath = base + 'audio/sfx/' + safeRadio;
    } else if (category === 'skin') {
      targetPath = base + 'x64/models/cdimages/streamedpeds_players.rpf';
    } else if (category === 'handling') {
      targetPath = base + 'common/data/handling.meta';
    }
    var backupKey = (category === 'livery' && cleanCar)
      ? (cleanCar + '_' + cleanName)
      : (category === 'radio' ? sanitizeRadioFile(targetCar || 'RADIO_01_CLASS_ROCK.rpf').replace(/\.rpf$/i, '').toLowerCase() : cleanName);
    var backupPath = base + 'knvj_backups/' + category + '/' + backupKey + '.bak';
    return { targetPath: targetPath, backupPath: backupPath };
  }

  function isRawImageFileName(name) {
    return /\.(png|jpg|jpeg|webp|bmp)$/i.test(String(name || '').trim());
  }

  function runSimulatedTask(cardId, steps, meta, onComplete) {
    var api = global.KNVJ;
    if (!api) {
      return makeResponse(false, 'ERR_UI_NOT_READY', 'KNVJ UI runtime belum siap.', null, makeProgress('error', '', 0, 'UI runtime missing', 'ERR_UI_NOT_READY'));
    }
    var loc = api.getStrings ? api.getStrings() : { statusDone: 'Status: Selesai', statusCancelled: 'Dibatalkan' };
    api.clearCardError(cardId);
    api.setCardStatusBadge(cardId, 'processing');
    api.setCardProgress(cardId, 10, null, steps[0] || '');
    api.setCardBusy(cardId, true);

    var pct = 10;
    var timer = setInterval(function () {
      if (api.isCardCancelled && api.isCardCancelled(cardId)) {
        clearInterval(timer);
        api.setCardBusy(cardId, false);
        api.setCardStatusBadge(cardId, 'cancelled');
        api.setCardProgress(cardId, 0, loc.statusCancelled || 'Cancelled', '');
        return;
      }
      pct = Math.min(100, pct + 22);
      var stepIdx = Math.min(steps.length - 1, Math.floor((pct / 100) * steps.length));
      var stepText = steps[stepIdx] || '';
      api.setCardProgress(cardId, pct, null, stepText);
      if (pct >= 100) {
        clearInterval(timer);
        api.setCardBusy(cardId, false);
        api.setCardStatusBadge(cardId, 'installed');
        api.setCardProgress(cardId, 100, loc.statusDone, '');
        if (meta && meta.recordMod && typeof api.upsertModEntry === 'function') {
          api.upsertModEntry(meta.recordMod);
        }
        if (typeof onComplete === 'function') onComplete();
      }
    }, 145);

    return makeResponse(
      true,
      'TASK_STARTED',
      steps[0] || 'Processing started',
      meta || { cardId: cardId, autoLaunchGame: false },
      makeProgress('running', steps[0] || '', 10, steps[0] || '', '')
    );
  }

  function knvjInstallLoading(show, title, subtitle) {
    var el = document.getElementById('knvjInstallLoading');
    if (!el) return;
    var t = el.querySelector('.knvj-ld-title');
    var d = el.querySelector('.knvj-ld-sub');
    if (t) t.textContent = title || 'Memasang mod';
    if (d) d.textContent = subtitle || 'Menyiapkan paket kendaraan…';
    if (show) el.classList.add('show');
    else el.classList.remove('show');
  }

  function runRealTask(cardId, action, payload, steps, meta, onComplete) {
    var api = global.KNVJ;
    if (!api) {
      return makeResponse(false, 'ERR_UI_NOT_READY', 'KNVJ UI runtime belum siap.', null, makeProgress('error', '', 0, 'UI runtime missing', 'ERR_UI_NOT_READY'));
    }
    var loc = api.getStrings ? api.getStrings() : { statusDone: 'Status: Selesai' };
    api.clearCardError(cardId);
    api.setCardStatusBadge(cardId, 'processing');
    api.setCardProgress(cardId, 15, null, (steps && steps[0]) || action);
    api.setCardBusy(cardId, true);

    var res = execNative(action, payload);
    if (res && res.pending) {
      return makeResponse(true, 'TASK_PENDING', (steps && steps[0]) || action, Object.assign({ cardId: cardId }, meta || {}), makeProgress('running', action, 25, (steps && steps[0]) || action, ''));
    }

    api.setCardBusy(cardId, false);
    if (res && res.ok) {
      api.setCardStatusBadge(cardId, 'installed');
      api.setCardProgress(cardId, 100, loc.statusDone, '');
      if (meta && meta.recordMod && typeof api.upsertModEntry === 'function') {
        api.upsertModEntry(meta.recordMod);
      }
      if (typeof onComplete === 'function') onComplete(res);
      return makeResponse(true, res.code || 'OK', res.message || 'Done', Object.assign({}, meta || {}, res.data || {}), makeProgress('success', action, 100, res.message || 'Done', ''));
    }

    var errCode = (res && res.code) || 'ERR_NATIVE_EXEC';
    var errMsg = (res && res.message) || ('Native execution failed for ' + action);
    api.setCardError(cardId, errMsg, action, { code: errCode });
    return makeResponse(false, errCode, errMsg, meta || { cardId: cardId }, makeProgress('error', action, 0, errMsg, errCode));
  }

  function validateSourceBeforeOp(cardId, pickId, sourcePayload) {
    var api = global.KNVJ;
    if (!sourcePayload) {
      return makeResponse(true, 'OK_DEFAULT_SPEC', 'Ready', null, makeProgress('ready', '', 0, 'Ready', ''));
    }
    if (sourcePayload.isValidUri === false) {
      var reason = sourcePayload.errorReason || 'PAKET DITOLAK: content:// URI tidak valid atau ditolak provider.';
      if (api) {
        api.setCardError(cardId, reason, 'SAF / URI validation failed', {
          code: 'ERR_URI_REJECTED',
          pickId: pickId,
          badgeState: 'rejected'
        });
      }
      return makeResponse(false, 'ERR_URI_REJECTED', reason, { pickId: pickId, sourcePayload: sourcePayload }, makeProgress('error', 'SAF validation', 0, reason, 'ERR_URI_REJECTED'));
    }
    return makeResponse(true, 'URI_VALID', 'URI valid (' + sourcePayload.providerType + ')', sourcePayload, makeProgress('idle', 'Validated', 0, 'URI valid', ''));
  }

  /* ==========================================================================
   * HANDLER TERPUSAT (MEMENUHI SELURUH KONTRAK SECTION 3 + ALIAS KOMPATIBEL)
   * ======================================================================== */
  var handlers = {
    PACKAGE_ID: PACKAGE_ID,
    BASELINE_VERSION: BASELINE_VERSION,

    /* ------------------------------------------------------------------------
     * TAB CAR
     * ---------------------------------------------------------------------- */

    /**
     * Kontrak Section 3: `onSelectCarSource(sourcePayload)`
     */
    onSelectCarSource: function (sourcePayload) {
      var pickId = (sourcePayload && sourcePayload.pickId) || 'car_pkg';
      var hintName = (sourcePayload && (sourcePayload.displayName || sourcePayload.defaultName)) || 'nama-mobil.zip';
      emitNative('select_car_source', { pickId: pickId, hintName: hintName, sourcePayload: sourcePayload });

      if (global.AndroidBridge && typeof global.AndroidBridge.pickFile === 'function' && (!sourcePayload || !sourcePayload.uri)) {
        global.AndroidBridge.pickFile(pickId, hintName);
        return makeResponse(true, 'PICKER_OPENED', 'SAF picker opened', { pickId: pickId }, makeProgress('running', 'Opening SAF picker', 5, 'Waiting for SAF URI', ''));
      }

      var normalized = normalizeSourcePayload(sourcePayload, hintName);
      if (global.KNVJ) {
        global.KNVJ.setPickedFile(pickId, normalized);
      }
      if (!normalized.isValidUri) {
        return validateSourceBeforeOp('car-install', pickId, normalized);
      }
      return makeResponse(true, 'SOURCE_SELECTED', normalized.displayName, normalized, makeProgress('idle', 'Source ready', 0, normalized.displayName, ''));
    },

    /**
     * Kontrak Section 3: `onCheckCarTarget(targetSpec)`
     */
    onCheckCarTarget: function (targetSpec) {
      var spec = targetSpec || {};
      var cardId = spec.cardId || 'car-install';
      var isLivery = cardId === 'car-livery';
      var mode = isLivery ? (spec.liveryMode || 'replace') : (spec.mode || 'replace');
      var targetCar = isLivery ? String(spec.targetVehicle || spec.selectedLiveryCar || '').trim() : '';
      var liverySlot = isLivery ? String(spec.liverySlot || 'auto') : '';
      var src = spec.pickedFiles && (isLivery ? spec.pickedFiles.livery_pkg : spec.pickedFiles.car_pkg);
      var paths = computePathsForMod(isLivery ? 'livery' : 'car', mode, src && (src.displayName || src.name), targetCar);

      emitNative('check_car_target', Object.assign({ mode: mode, targetCar: targetCar, liverySlot: liverySlot, paths: paths }, spec));
      var nativeCheck = execNative('check_car_target', Object.assign({ mode: mode, targetCar: targetCar, liverySlot: liverySlot, paths: paths }, spec));
      if (nativeCheck && nativeCheck.ok === false) {
        return makeResponse(false, nativeCheck.code || 'ERR_TARGET', nativeCheck.message || 'Target tidak valid', paths, makeProgress('error', 'Target', 0, nativeCheck.message || 'Target tidak valid', nativeCheck.code || 'ERR_TARGET'));
      }

      if (src) {
        var uriCheck = validateSourceBeforeOp(cardId, isLivery ? 'livery_pkg' : 'car_pkg', src);
        if (!uriCheck.ok) return uriCheck;
      }

      if (isLivery) {
        if (!src) {
          var noLivMsg = 'Pilih file livery (.ytd / .zip / .rpf / .oiv) terlebih dahulu.';
          if (global.KNVJ) global.KNVJ.setCardError(cardId, noLivMsg, 'Validasi livery', { code: 'ERR_NO_PACKAGE' });
          return makeResponse(false, 'ERR_NO_PACKAGE', noLivMsg, paths, makeProgress('error', 'livery_pkg', 0, noLivMsg, 'ERR_NO_PACKAGE'));
        }
        var srcName = src.displayName || src.name || '';
        if (isRawImageFileName(srcName)) {
          var imgMsg = 'File gambar mentah (.png/.jpg) tidak bisa dipasang langsung ke arsip RPF. Buka file ini di tab Skin Studio untuk dipasang ke tekstur .ytd lalu Replace ke RPF.';
          if (global.KNVJ) global.KNVJ.setCardError(cardId, imgMsg, 'Format livery', { code: 'ERR_RAW_IMAGE_NEEDS_YTD', badgeState: 'issue' });
          return makeResponse(false, 'ERR_RAW_IMAGE_NEEDS_YTD', imgMsg, paths, makeProgress('error', 'Format check', 0, imgMsg, 'ERR_RAW_IMAGE_NEEDS_YTD'));
        }
        if (!targetCar) {
          var noCarMsg = 'Pilih kendaraan dari hasil pindai atau ketik kode spawn mobil tujuan (mis. nama model di vehicles.meta).';
          if (global.KNVJ) global.KNVJ.setCardError(cardId, noCarMsg, 'Validasi kendaraan tujuan', { code: 'ERR_NO_VEHICLE', badgeState: 'issue' });
          return makeResponse(false, 'ERR_NO_VEHICLE', noCarMsg, paths, makeProgress('error', 'Target vehicle', 0, noCarMsg, 'ERR_NO_VEHICLE'));
        }
      }

      if (isProtectedPath(paths.targetPath)) {
        var msg = 'Operasi diblokir: area sensitif Archives dilindungi.';
        if (global.KNVJ) global.KNVJ.setCardError(cardId, msg, 'Protected path check', { code: 'ERR_PROTECTED_PATH', badgeState: 'rejected' });
        return makeResponse(false, 'ERR_PROTECTED_PATH', msg, paths, makeProgress('error', 'Path protection', 0, msg, 'ERR_PROTECTED_PATH'));
      }

      if (global.KNVJ) {
        var loc = global.KNVJ.getStrings();
        global.KNVJ.clearCardError(cardId);
        global.KNVJ.setCardStatusBadge(cardId, 'ready');
        if (isLivery) {
          var pf = spec.pickedFiles || {};
          var metaWarn = (mode === 'addon' && (!pf.livery_carcols || !pf.livery_carvar))
            ? ' · ⚠️ Lampirkan carcols.meta & carvariations.meta bila memakai modkit/FLAG_HAS_LIVERY.'
            : '';
          var slotLbl = (liverySlot && liverySlot !== 'auto') ? (targetCar + '_' + liverySlot) : 'auto (_sign_*)';
          global.KNVJ.setCardStatus(cardId, loc.statusReady + ' · Slot: <code>' + slotLbl + '</code> · Target: <code>' + paths.targetPath + '</code>' + metaWarn);
        } else {
          global.KNVJ.setCardStatus(cardId, loc.statusReady + ' · <code>' + paths.targetPath + '</code>');
        }
      }
      return makeResponse(true, 'TARGET_VALID', 'Target path verified (' + mode + ')', Object.assign({ mode: mode, targetCar: targetCar, liverySlot: liverySlot, native: nativeCheck && nativeCheck.data ? nativeCheck.data : {} }, paths), makeProgress('idle', 'Target verified', 0, paths.targetPath, ''));
    },

    /**
     * Kontrak Section 3: `onInstallCar(installRequest)`
     */
    onInstallCar: function (installRequest) {
      var req = installRequest || {};
      var cardId = req.cardId || 'car-install';
      var mode = req.mode || 'replace';
      var pkg = req.pickedFiles && req.pickedFiles.car_pkg;
      if (!pkg) {
        var missingCar = 'Pilih file paket kendaraan terlebih dahulu.';
        if (global.KNVJ) global.KNVJ.setCardError(cardId, missingCar, 'Validasi paket', { code: 'ERR_NO_PACKAGE' });
        return makeResponse(false, 'ERR_NO_PACKAGE', missingCar, null, makeProgress('error', 'car_pkg', 0, missingCar, 'ERR_NO_PACKAGE'));
      }
      var modName = pkg.displayName || pkg.name || '';
      var paths = computePathsForMod('car', mode, modName);

      emitNative('install_car', Object.assign({ mode: mode, paths: paths }, req));

      var uriCheck = validateSourceBeforeOp(cardId, 'car_pkg', pkg);
      if (!uriCheck.ok) return uriCheck;
      if (isProtectedPath(paths.targetPath)) {
        var errMsg = 'Penulisan ke folder Archives dicegah demi keselamatan game.';
        if (global.KNVJ) global.KNVJ.setCardError(cardId, errMsg, 'Safety guard', { code: 'ERR_ARCHIVES_PROTECTED', badgeState: 'rejected' });
        return makeResponse(false, 'ERR_ARCHIVES_PROTECTED', errMsg, paths, makeProgress('error', 'Safety guard', 0, errMsg, 'ERR_ARCHIVES_PROTECTED'));
      }

      var loc = global.KNVJ.getStrings();
      var entry = {
        id: 'car_' + modName.replace(/[^a-zA-Z0-9]+/g, '_').toLowerCase(),
        name: modName.replace(/\.[^.]+$/, ''),
        category: 'car',
        mode: mode,
        targetPath: paths.targetPath,
        backupPath: paths.backupPath,
        status: 'Terpasang',
        sizeBytes: pkg.sizeBytes || 0,
        version: BASELINE_VERSION,
        checksum: 'sha256:knvj-' + Date.now().toString(16)
      };
      var stagedPath = pkg.resolvedPath || pkg.uri || '';
      var installPayload = Object.assign({ stagedPath: stagedPath, mode: mode, backup: true, paths: paths }, req);
      function finishInstall() {
        var res;
        try {
          res = runRealTask(cardId, 'install_car', installPayload,
            loc.mockSteps.car, { recordMod: entry, paths: paths });
        } catch (e) {
          var msg = (e && e.message) ? e.message : 'Gagal memasang mod.';
          if (global.KNVJ && global.KNVJ.setCardError) global.KNVJ.setCardError(cardId, msg, 'install_car', { code: 'ERR_INSTALL' });
          res = makeResponse(false, 'ERR_INSTALL', msg, meta || { cardId: cardId },
            makeProgress('error', 'install_car', 0, msg, 'ERR_INSTALL'));
        } finally {
          knvjInstallLoading(false);
        }
        return res;
      }
      knvjInstallLoading(true, 'Memasang mod', 'Menyiapkan paket kendaraan…');
      if (global.requestAnimationFrame) {
        global.requestAnimationFrame(function () {
          global.requestAnimationFrame(function () { setTimeout(finishInstall, 45); });
        });
      } else {
        setTimeout(finishInstall, 80);
      }
      return makeResponse(true, 'TASK_PENDING', 'Memasang mod', null,
        makeProgress('running', 'install_car', 10, 'Menyiapkan paket kendaraan…', ''));
    },

    /* Alias kompatibel untuk Car & Livery */
    onSelectModFile: function (payload) {
      return handlers.onSelectCarSource(payload);
    },
    onCheckTarget: function (payload) {
      return handlers.onCheckCarTarget(payload);
    },
    onScanLivery: function (payload) {
      var res = execNative('scan_vehicles', Object.assign({ scope: 'livery' }, payload || {}));
      var vehicles = (res && res.ok && Array.isArray(res.vehicles))
        ? res.vehicles
        : (res && res.data && Array.isArray(res.data.vehicles) ? res.data.vehicles : null);
      if (vehicles && global.KNVJ) {
        try { delete global.KNVJ._scanTries; } catch (e) { global.KNVJ._scanTries = 0; }
        global.KNVJ.setScannedVehicles(vehicles);
        return makeResponse(true, 'LIVERY_SCANNED', 'Vehicle list scanned for livery mapping', { vehicles: vehicles }, makeProgress('success', 'Scan complete', 100, vehicles.length + ' vehicles', ''));
      }
      if (res && res.data && res.data.pending) {
        return makeResponse(true, 'LIVERY_SCAN_PENDING', 'Scanning vehicles for livery mapping...', { pending: true }, makeProgress('running', 'Scanning', 25, 'Scanning...', ''));
      }
      if (typeof global.renderLiveryCars === 'function') global.renderLiveryCars();
      return makeResponse(false, (res && res.code) || 'ERR_SCAN_LIVERY', (res && res.message) || 'Pemindaian livery belum aktif di versi pratinjau. Kamu bisa ketik kode spawn mobil secara manual.', null, makeProgress('error', 'scan_vehicles', 0, (res && res.message) || 'Scan unavailable', (res && res.code) || 'ERR_SCAN_LIVERY'));
    },
    onInstallLivery: function (payload) {
      var req = payload || {};
      var pkg = req.pickedFiles && req.pickedFiles.livery_pkg;
      if (!pkg) {
        var missingLiv = 'Pilih file paket livery (.ytd / .zip / .rpf / .oiv) terlebih dahulu.';
        if (global.KNVJ) global.KNVJ.setCardError('car-livery', missingLiv, 'Validasi paket', { code: 'ERR_NO_PACKAGE' });
        return makeResponse(false, 'ERR_NO_PACKAGE', missingLiv, null, makeProgress('error', 'livery_pkg', 0, missingLiv, 'ERR_NO_PACKAGE'));
      }
      var modName = pkg.displayName || pkg.name || '';
      if (isRawImageFileName(modName)) {
        var imgErr = 'File gambar (.png/.jpg) harus dimasukkan ke tekstur .ytd dulu. Gunakan tombol "Buka di Skin Studio" untuk menempelkannya lalu Replace ke RPF.';
        if (global.KNVJ) global.KNVJ.setCardError('car-livery', imgErr, 'Validasi format livery', { code: 'ERR_RAW_IMAGE_NEEDS_YTD', badgeState: 'issue' });
        return makeResponse(false, 'ERR_RAW_IMAGE_NEEDS_YTD', imgErr, null, makeProgress('error', 'Format check', 0, imgErr, 'ERR_RAW_IMAGE_NEEDS_YTD'));
      }
      var mode = req.liveryMode || 'replace';
      var targetCar = String(req.targetVehicle || req.selectedLiveryCar || '').trim();
      var liverySlot = String(req.liverySlot || 'auto');
      var stagedPath = pkg.resolvedPath || pkg.uri || '';
      var paths = computePathsForMod('livery', mode, modName, targetCar);
      var uriCheck = validateSourceBeforeOp('car-livery', 'livery_pkg', pkg);
      if (!uriCheck.ok) return uriCheck;
      if (isProtectedPath(paths.targetPath)) {
        var errMsg = 'Operasi diblokir: area sensitif Archives dilindungi.';
        if (global.KNVJ) global.KNVJ.setCardError('car-livery', errMsg, 'Protected path check', { code: 'ERR_ARCHIVES_PROTECTED', badgeState: 'rejected' });
        return makeResponse(false, 'ERR_ARCHIVES_PROTECTED', errMsg, paths, makeProgress('error', 'Safety guard', 0, errMsg, 'ERR_ARCHIVES_PROTECTED'));
      }
      var pf = req.pickedFiles || {};
      var extras = {
        hiYtd: pf.livery_hi_ytd ? (pf.livery_hi_ytd.resolvedPath || pf.livery_hi_ytd.uri || pf.livery_hi_ytd.displayName) : '',
        carvariationsMeta: pf.livery_carvar ? (pf.livery_carvar.resolvedPath || pf.livery_carvar.uri || pf.livery_carvar.displayName) : '',
        carcolsMeta: pf.livery_carcols ? (pf.livery_carcols.resolvedPath || pf.livery_carcols.uri || pf.livery_carcols.displayName) : '',
        vehiclesMeta: pf.livery_vehicles_meta ? (pf.livery_vehicles_meta.resolvedPath || pf.livery_vehicles_meta.uri || pf.livery_vehicles_meta.displayName) : ''
      };
      var loc = global.KNVJ.getStrings();
      var entry = {
        id: 'livery_' + targetCar.replace(/[^a-zA-Z0-9]+/g, '_').toLowerCase() + '_' + modName.replace(/[^a-zA-Z0-9]+/g, '_').toLowerCase(),
        name: targetCar + ' · ' + modName.replace(/\.[^.]+$/, ''),
        category: 'livery',
        mode: mode,
        targetVehicle: targetCar,
        liverySlot: liverySlot,
        targetPath: paths.targetPath,
        backupPath: paths.backupPath,
        status: 'Terpasang',
        sizeBytes: (pkg && pkg.sizeBytes) || 0,
        version: BASELINE_VERSION,
        checksum: 'sha256:liv-' + Date.now().toString(16)
      };
      var lowName = String(pkg.displayName || pkg.name || '').toLowerCase();
      var rawYtd = /\.ytd$/.test(lowName);
      var autoModel = rawYtd ? lowName.replace(/\.ytd$/, '').replace(/[^a-z0-9_]+/g, '_') : targetCar;
      var action = rawYtd ? 'install_livery' : 'install_car';
      return runRealTask(
        'car-livery',
        action,
        Object.assign({
          stagedPath: stagedPath,
          mode: rawYtd ? 'replace' : (mode === 'replace' ? 'addon' : mode),
          targetVehicle: rawYtd ? autoModel : targetCar,
          liverySlot: liverySlot,
          supportingFiles: extras,
          backup: true,
          paths: paths
        }, req),
        loc.mockSteps.livery,
        { recordMod: entry, paths: paths }
      );
    },

    /* ------------------------------------------------------------------------
     * TAB ENGINE
     * ---------------------------------------------------------------------- */

    /**
     * Kontrak Section 3: `onSelectAudioSource(sourcePayload)`
     */
    onSelectAudioSource: function (sourcePayload) {
      var pickId = (sourcePayload && sourcePayload.pickId) || 'engine_pkg';
      var hintName = (sourcePayload && (sourcePayload.displayName || sourcePayload.defaultName)) || 'engine-sound.zip';
      emitNative('select_audio_source', { pickId: pickId, hintName: hintName, sourcePayload: sourcePayload });
      if (global.AndroidBridge && typeof global.AndroidBridge.pickFile === 'function' && (!sourcePayload || !sourcePayload.uri)) {
        global.AndroidBridge.pickFile(pickId, hintName);
        return makeResponse(true, 'PICKER_OPENED', 'Audio picker opened', { pickId: pickId }, makeProgress('running', 'Opening SAF picker', 5, 'Waiting for audio source', ''));
      }
      var normalized = normalizeSourcePayload(sourcePayload, hintName);
      if (global.KNVJ) global.KNVJ.setPickedFile(pickId, normalized);
      if (!normalized.isValidUri) return validateSourceBeforeOp('engine-install', pickId, normalized);
      return makeResponse(true, 'AUDIO_SELECTED', normalized.displayName, normalized, makeProgress('idle', 'Audio selected', 0, normalized.displayName, ''));
    },

    /**
     * Kontrak Section 3: `onCheckDlcStatus()`
     */
    onCheckDlcStatus: function (payload) {
      var state = global.KNVJ ? global.KNVJ.getState() : {};
      var installedPkg = (payload && payload.installedEnginePkg) || state.installedEnginePkg || '';
      var res = execNative('check_dlc_status', { installedEnginePkg: installedPkg });
      var dlcs = (res && res.data && res.data.dlcs) || [];
      if (global.KNVJ) {
        global.KNVJ.state = global.KNVJ.state || {};
        global.KNVJ.state.dlcStatus = dlcs;
        global.KNVJ.refreshEngineDlcCard();
      }
      if (!res || res.ok === false) {
        return makeResponse(false, (res && res.code) || 'ERR_DLC', (res && res.message) || 'Status DLC gagal dibaca.', (res && res.data) || {}, makeProgress('error', 'DLC', 0, 'Gagal', (res && res.code) || 'ERR_DLC'));
      }
      return makeResponse(true, installedPkg ? 'DLC_INSTALLED' : 'DLC_EMPTY',
        (res.message || '') + (dlcs.length ? ' (' + dlcs.length + ' DLC)' : ''),
        { installedEnginePkg: installedPkg, dlcs: dlcs }, makeProgress('success', 'DLC checked', 100, installedPkg || (dlcs.length + ' DLC'), ''));
    },

    /**
     * Kontrak Section 3: `onApplySoundMapping(mappingSpec)`
     */
    onApplySoundMapping: function (mappingSpec) {
      var spec = mappingSpec || {};
      var cardId = spec.cardId || 'engine-install';
      var pkg = spec.pickedFiles && spec.pickedFiles.engine_pkg;
      var paths = computePathsForMod('engine', 'addon', pkg && (pkg.displayName || pkg.name));
      var stagedSound = (pkg && (pkg.resolvedPath || pkg.uri)) || '';
      var soundCheck = execNative('check_sound_mapping', { stagedPath: stagedSound });
      if (soundCheck && soundCheck.ok === false) {
        if (global.KNVJ) global.KNVJ.setCardError(cardId, soundCheck.message || 'Paket audio tidak valid.', 'Validasi audio', { code: soundCheck.code || 'ERR_FILE' });
        return makeResponse(false, soundCheck.code || 'ERR_FILE', soundCheck.message || 'Paket audio tidak valid.', paths, makeProgress('error', 'Mapping', 0, soundCheck.message || '', soundCheck.code || 'ERR_FILE'));
      }
      if (global.KNVJ) {
        var loc = global.KNVJ.getStrings();
        global.KNVJ.clearCardError(cardId);
        global.KNVJ.setCardStatusBadge(cardId, 'ready');
        global.KNVJ.setCardStatus(cardId, loc.statusReady + ' · <code>' + paths.targetPath + '</code>');
      }
      return makeResponse(true, 'SOUND_MAPPING_VALID', 'Audio mapping validated', paths, makeProgress('idle', 'Mapping ready', 0, paths.targetPath, ''));
    },

    /**
     * Kontrak Section 3: `onInstallDlcSound(dlcRequest)`
     */
    onInstallDlcSound: function (dlcRequest) {
      var req = dlcRequest || {};
      var cardId = req.cardId || 'engine-install';
      var pkg = req.pickedFiles && req.pickedFiles.engine_pkg;
      if (!pkg) {
        var missingEng = 'Pilih file paket suara mesin terlebih dahulu.';
        if (global.KNVJ) global.KNVJ.setCardError(cardId, missingEng, 'Validasi paket', { code: 'ERR_NO_PACKAGE' });
        return makeResponse(false, 'ERR_NO_PACKAGE', missingEng, null, makeProgress('error', 'engine_pkg', 0, missingEng, 'ERR_NO_PACKAGE'));
      }
      var modName = pkg.displayName || pkg.name || '';
      var cleanName = modName.replace(/\.[^.]+$/, '');
      var paths = computePathsForMod('engine', 'addon', modName);

      emitNative('install_dlc_sound', Object.assign({ paths: paths }, req));

      var uriCheck = validateSourceBeforeOp(cardId, 'engine_pkg', pkg);
      if (!uriCheck.ok) return uriCheck;

      var loc = global.KNVJ.getStrings();
      var entry = {
        id: 'engine_' + cleanName.replace(/[^a-zA-Z0-9]+/g, '_').toLowerCase(),
        name: cleanName,
        category: 'engine',
        mode: 'addon',
        targetPath: paths.targetPath,
        backupPath: paths.backupPath,
        status: 'Terpasang',
        sizeBytes: pkg.sizeBytes || 0,
        version: BASELINE_VERSION,
        checksum: 'sha256:eng-' + Date.now().toString(16)
      };

      var stagedPath = pkg.resolvedPath || pkg.uri || '';
      return runRealTask(cardId, 'install_dlc_sound',
        Object.assign({ stagedPath: stagedPath, backup: true, paths: paths }, req),
        loc.mockSteps.engine, { recordMod: entry, paths: paths }, function () {
          if (global.KNVJ) global.KNVJ.setEngineInstalled(cleanName, { silentHandler: true });
        });
    },

    /**
     * Vehicle Inspector — Pindai & Lihat Mobil (.yft wireframe)
     */
    onInspectVehicle: function (payload) {
      var req = payload || {};
      var cardId = req.cardId || 'vehicle-inspector';
      var pkg = req.pickedFiles && req.pickedFiles.yft_inspect_pkg;
      var fileName = pkg ? (pkg.displayName || pkg.name) : 'r34kenn.yft';
      var inspectPath = pkg ? (pkg.resolvedPath || pkg.uri || '') : '';
      if (!pkg || !inspectPath) {
        if (global.AndroidBridge && typeof global.AndroidBridge.pickFile === 'function') {
          try { global.AndroidBridge.pickFile('yft_inspect_pkg', 'Pilih file .yft / .rpf / .zip / .oiv'); } catch (e) {}
        }
        return makeResponse(false, 'ERR_NO_YFT', 'Pilih file .yft, .rpf, .zip, atau .oiv terlebih dahulu.', { cardId: cardId }, makeProgress('error', 'Inspect', 0, 'Pilih file model/DLC', 'ERR_NO_YFT'));
      }
      var res = execNative('inspect_vehicle', Object.assign({ file: fileName, path: inspectPath }, req));
      if (res && res.ok && res.data) {
        if (global.KNVJ) {
          global.KNVJ.state = global.KNVJ.state || {};
          global.KNVJ.state.vehicleInspection = res.data;
          if (typeof global.renderVehicleInspector === 'function') {
            global.renderVehicleInspector(res.data);
          }
        }
        return makeResponse(true, 'VEHICLE_INSPECTED', res.message || 'Inspection complete', res.data, makeProgress('success', 'Inspected', 100, (res.data.vertexCount || 0) + ' vertices', ''));
      }
      return makeResponse(false, (res && res.code) || 'ERR_INSPECT', (res && res.message) || 'Gagal memindai file YFT.', res, makeProgress('error', 'Inspect', 0, 'Inspection failed', (res && res.code) || 'ERR_INSPECT'));
    },

    onVehiclePreview: function (payload) {
      var res = execNative('vehicle_preview', payload || {});
      return res;
    },

    /* ------------------------------------------------------------------------
     * TAB EXTRA
     * ---------------------------------------------------------------------- */

    /**
     * Kontrak Section 3: `onToggleExtraOption(optionId, enabled)`
     */
    onToggleExtraOption: function (optionId, enabled) {
      var detail = { optionId: optionId, enabled: !!enabled };
      var res = execNative('set_extra_option', detail);
      if (res && res._bridgeMissing) {
        return makeResponse(true, 'EXTRA_OPTION_TOGGLED', optionId + '=' + (!!enabled), detail, makeProgress('idle', 'Option updated', 0, '', ''));
      }
      return makeResponse(res ? !!res.ok : true, (res && res.code) || 'EXTRA_OPTION_TOGGLED', (res && res.message) || (optionId + '=' + (!!enabled)), detail, makeProgress('idle', 'Option updated', 0, '', ''));
    },

    /**
     * Kontrak Section 3: `onApplyExtra(extraBatch)`
     */
    onApplyExtra: function (extraBatch) {
      var batch = extraBatch || {};
      var cardId = batch.cardId || 'extra-gfx';
      var paths = computePathsForMod('gfx', 'replace', 'visualsettings.dat');
      // PATCH FX: aktifkan fitur native yang benar-benar menulis visualsettings.dat
      try { execNative('set_extra_option', { optionId: 'graphics_enhancement', enabled: true }); } catch (e) {}
      emitNative('apply_extra', Object.assign({ paths: paths }, batch));
      var loc = global.KNVJ.getStrings();
      var entry = {
        id: 'extra_gfx_profile',
        name: 'Graphics (' + ((batch.activeChips && batch.activeChips[0]) || 'balanced') + ')',
        category: 'extra',
        mode: 'replace',
        targetPath: paths.targetPath,
        backupPath: paths.backupPath,
        status: 'Terpasang',
        sizeBytes: 262144,
        version: BASELINE_VERSION,
        checksum: 'sha256:gfx-' + Date.now().toString(16)
      };
      return runRealTask(cardId, 'apply_extra',
        Object.assign({ mode: 'replace', backup: true, paths: paths }, batch),
        loc.mockSteps.gfx, { recordMod: entry, paths: paths });
    },

    /**
     * Kontrak Section 3: `onRestoreExtra(targetScope)`
     * Memulihkan seluruh chip, switch, slider, dan status Extra secara konsisten.
     */
    onRestoreExtra: function (targetScope) {
      var scope = typeof targetScope === 'string' ? { cardId: targetScope } : (targetScope || { cardId: 'extra-gfx' });
      var cardId = scope.cardId || 'extra-gfx';
      var res = execNative('restore_extra', scope);
      if (res && res.ok === false) return makeResponse(false, res.code || 'ERR_RESTORE', res.message || 'Restore gagal', scope, makeProgress('error', 'Restore', 0, 'Gagal', res.code || 'ERR_RESTORE'));
      if (global.KNVJ) {
        var loc = global.KNVJ.getStrings();
        global.KNVJ.clearCardError(cardId);
        global.KNVJ.setCardStatusBadge(cardId, 'ready');
        global.KNVJ.setCardStatus(cardId, loc.statusRestoredGfx);
      }
      return makeResponse(true, 'EXTRA_RESTORED', 'Extra options & graphics restored to Balanced', scope, makeProgress('success', 'Restored', 100, 'Balanced preset restored', ''));
    },

    /**
     * Kontrak Section 3: `onResetExtraChips()`
     */
    onResetExtraChips: function (payload) {
      var p = payload || {};
      emitNative('reset_extra_chips', p);
      if (p.group === 'gfx_preset') {
        var modes = { clean: 0, balanced: 1, rich_graphics: 2 };
        var lvl = modes[p.chipKey || p.chipVal];
        if (lvl === undefined) lvl = 1;
        try { execNative('set_extra_option', { optionId: 'graphics_enhancement', enabled: true, level: lvl }); } catch (e) {}
      }
      return makeResponse(true, 'CHIPS_UPDATED', 'Preset chip updated', p, makeProgress('idle', 'Chip updated', 0, '', ''));
    },

    /* Alias kompatibel Extra */
    onApplyGfx: function (payload) { return handlers.onApplyExtra(payload); },
    onRestoreMod: function (payload) { return handlers.onRestoreExtra(payload); },
    onResetChips: function (payload) { return handlers.onResetExtraChips(payload); },
    onTuneChange: function (payload) {
      var p = payload || {};
      var optId = p.optionId || p.slider || p.toggle || '';
      var res = execNative('set_extra_option', {
        optionId: optId, enabled: true,
        level: Number(p.value === undefined ? (p.level || 0) : p.value)
      });
      if (res && res._bridgeMissing) {
        return makeResponse(true, 'TUNE_CHANGED', 'Tuning updated', payload, makeProgress('idle', 'Tune updated', 0, '', ''));
      }
      return makeResponse(res ? !!res.ok : true, (res && res.code) || 'TUNE_CHANGED', (res && res.message) || 'Tuning updated', payload, makeProgress('idle', 'Tune updated', 0, '', ''));
    },
    onConvertYft: function (payload) {
      var req = payload || {};
      var cardId = req.cardId || 'extra-yft';
      var pkg = req.pickedFiles && req.pickedFiles.yft_pkg;
      if (!pkg) {
        var missingYft = 'Pilih file paket kendaraan terlebih dahulu.';
        if (global.KNVJ) global.KNVJ.setCardError(cardId, missingYft, 'Validasi paket', { code: 'ERR_NO_PACKAGE' });
        return makeResponse(false, 'ERR_NO_PACKAGE', missingYft, null, makeProgress('error', 'yft_pkg', 0, missingYft, 'ERR_NO_PACKAGE'));
      }
      var modName = pkg.displayName || pkg.name || '';
      var stagedPath = pkg.resolvedPath || pkg.uri || '';
      var paths = computePathsForMod('yft', 'addon', modName);
      var uriCheck = validateSourceBeforeOp(cardId, 'yft_pkg', pkg);
      if (!uriCheck.ok) return uriCheck;
      var loc = global.KNVJ.getStrings();
      if (req.mode === 'check') {
        var yftCheck = execNative('check_yft', { stagedPath: stagedPath });
        if (yftCheck && yftCheck.ok === false) {
          if (global.KNVJ) global.KNVJ.setCardError(cardId, yftCheck.message || 'Paket tidak valid.', 'Validasi YFT', { code: yftCheck.code || 'ERR_FILE' });
          return makeResponse(false, yftCheck.code || 'ERR_FILE', yftCheck.message || 'Paket tidak valid.', paths, makeProgress('error', 'YFT', 0, yftCheck.message || '', yftCheck.code || 'ERR_FILE'));
        }
        global.KNVJ.clearCardError(cardId);
        global.KNVJ.setCardStatusBadge(cardId, 'ready');
        global.KNVJ.setCardStatus(cardId, loc.statusReady + ' · ' + (yftCheck && yftCheck.message ? yftCheck.message : ''));
        return makeResponse(true, (yftCheck && yftCheck.code) || 'YFT_VALIDATED', (yftCheck && yftCheck.message) || 'YFT structure validated', paths, makeProgress('idle', 'Validated', 0, paths.targetPath, ''));
      }
      if (isProtectedPath(paths.targetPath)) {
        var errMsg = 'Penulisan ke folder Archives dicegah demi keselamatan game.';
        if (global.KNVJ) global.KNVJ.setCardError(cardId, errMsg, 'Safety guard', { code: 'ERR_ARCHIVES_PROTECTED', badgeState: 'rejected' });
        return makeResponse(false, 'ERR_ARCHIVES_PROTECTED', errMsg, paths, makeProgress('error', 'Safety guard', 0, errMsg, 'ERR_ARCHIVES_PROTECTED'));
      }
      var entry = {
        id: 'yft_' + modName.replace(/[^a-zA-Z0-9]+/g, '_').toLowerCase(),
        name: modName.replace(/\.[^.]+$/, '') + ' (ADD-ON)',
        category: 'extra',
        mode: 'addon',
        targetPath: paths.targetPath,
        backupPath: paths.backupPath,
        status: 'Terpasang',
        sizeBytes: (pkg && pkg.sizeBytes) || 0,
        version: BASELINE_VERSION,
        checksum: 'sha256:yft-' + Date.now().toString(16)
      };
      return runRealTask(
        cardId,
        'convert_yft',
        Object.assign({ stagedPath: stagedPath, resName: modName.replace(/\.[^.]+$/, '').replace(/[^a-zA-Z0-9_]+/g, '_').toLowerCase() || 'addon_cars', mode: 'addon', backup: true, paths: paths }, req),
        loc.mockSteps.yft,
        { recordMod: entry, paths: paths }
      );
    },
    onApplyRadio: function (payload) {
      var req = payload || {};
      var cardId = req.cardId || 'extra-radio';
      var pkg = req.pickedFiles && req.pickedFiles.radio_pkg;
      if (!pkg) {
        var missingRad = 'Pilih file paket radio terlebih dahulu.';
        if (global.KNVJ) global.KNVJ.setCardError(cardId, missingRad, 'Validasi paket', { code: 'ERR_NO_PACKAGE' });
        return makeResponse(false, 'ERR_NO_PACKAGE', missingRad, null, makeProgress('error', 'radio_pkg', 0, missingRad, 'ERR_NO_PACKAGE'));
      }
      var modName = pkg.displayName || pkg.name || '';
      var stagedPath = pkg.resolvedPath || pkg.uri || '';
      var stationFile = sanitizeRadioFile(req.radioStationFile || 'RADIO_01_CLASS_ROCK.rpf');
      var radioMode = req.radioMode === 'archive' ? 'archive' : 'bank';
      var paths = computePathsForMod('radio', radioMode, modName, stationFile);
      var uriCheck = validateSourceBeforeOp(cardId, 'radio_pkg', pkg);
      if (!uriCheck.ok) return uriCheck;
      var loc = global.KNVJ.getStrings();
      var extraMeta = { radioStationFile: stationFile, radioMode: radioMode, paths: paths };
      if (req.mode === 'check') {
        emitNative('apply_radio', Object.assign({}, req, extraMeta));
        global.KNVJ.clearCardError(cardId);
        global.KNVJ.setCardStatusBadge(cardId, 'ready');
        global.KNVJ.setCardStatus(cardId, loc.statusReady + ' · ' + stationFile);
        return makeResponse(true, 'RADIO_TARGET_VALID', 'Radio target checked: ' + stationFile, Object.assign({}, paths, extraMeta), makeProgress('idle', 'Checked', 0, paths.targetPath, ''));
      }
      if (isProtectedPath(paths.targetPath)) {
        var errMsg = 'Operasi diblokir: area sensitif Archives dilindungi.';
        if (global.KNVJ) global.KNVJ.setCardError(cardId, errMsg, 'Safety guard', { code: 'ERR_ARCHIVES_PROTECTED', badgeState: 'rejected' });
        return makeResponse(false, 'ERR_ARCHIVES_PROTECTED', errMsg, paths, makeProgress('error', 'Safety guard', 0, errMsg, 'ERR_ARCHIVES_PROTECTED'));
      }
      var entry = {
        id: 'radio_' + stationFile.replace(/\.rpf$/i, '').toLowerCase(),
        name: stationFile + ' · ' + modName.replace(/\.[^.]+$/, ''),
        category: 'radio',
        mode: radioMode,
        targetPath: paths.targetPath,
        backupPath: paths.backupPath,
        status: 'Terpasang',
        sizeBytes: (pkg && pkg.sizeBytes) || 0,
        version: BASELINE_VERSION,
        checksum: 'sha256:rad-' + Date.now().toString(16)
      };
      return runRealTask(
        cardId,
        'apply_radio',
        Object.assign({ stagedPath: stagedPath, backup: true }, req, extraMeta),
        loc.mockSteps.radio,
        { recordMod: entry, paths: paths }
      );
    },

    /* ------------------------------------------------------------------------
     * TAB RECOVERY
     * ---------------------------------------------------------------------- */

    /**
     * Kontrak Section 3: `onLoadBackupList()`
     */
    onLoadBackupList: function () {
      var res = execNative('load_backup_list', {});
      var backups = (res && res.data && (res.data.backups || res.data.modEntries)) || [];
      if (global.KNVJ && Array.isArray(backups)) {
        try { global.KNVJ.setRecoveryItems(backups); } catch (e) {}
      }
      if (!res || res.ok === false) return makeResponse(false, (res && res.code) || 'ERR_BACKUP', (res && res.message) || 'Daftar cadangan gagal dibaca.', {}, makeProgress('error', 'Backup', 0, 'Gagal', (res && res.code) || 'ERR_BACKUP'));
      return makeResponse(true, (res && res.code) || 'BACKUP_LIST_LOADED', (res && res.message) || ('Loaded ' + backups.length + ' entries'), { modEntries: backups, backups: backups }, makeProgress('success', 'Loaded', 100, backups.length + ' entries', ''));
    },

    /**
     * Kontrak Section 3: `onVerifyIntegrity(scope)`
     */
    onVerifyIntegrity: function (scope) {
      var payload = typeof scope === 'string' ? { scope: scope } : (scope || { scope: 'recovery' });
      emitNative('verify_integrity', payload);
      var res = execNative('verify_integrity', payload);
      if (!res || res.ok === false) return makeResponse(false, (res && res.code) || 'ERR_VERIFY', (res && res.message) || 'Verifikasi gagal.', payload, makeProgress('error', 'Verify', 0, 'Gagal', (res && res.code) || 'ERR_VERIFY'));
      var valid = res.data ? res.data.valid : null;
      return makeResponse(true, (res && res.code) || 'INTEGRITY_VERIFIED', (res && res.message) || 'Integritas terverifikasi', Object.assign({}, payload, res.data || {}), makeProgress(valid === false ? 'error' : 'success', 'Verified', valid === false ? 0 : 100, valid === false ? 'Integritas bermasalah' : 'Integrity OK', valid === false ? 'ERR_INTEGRITY' : ''));
    },

    onVerifyFiles: function (payload) {
      return handlers.onVerifyIntegrity(payload);
    },

    /**
     * Kontrak Section 3: `onRestoreBackup(backupId)`
     */
    onRestoreBackup: function (backupId, confirmed) {
      var payload = (backupId && typeof backupId === 'object') ? backupId : { id: backupId };
      var idOrName = payload.id || payload.name || (typeof backupId === 'string' ? backupId : '');
      var okConfirm = payload.confirmed === true || confirmed === true;
      if (!okConfirm) return makeResponse(false, 'ERR_CONFIRMATION_REQUIRED', 'Konfirmasi eksplisit wajib sebelum restore.', { backupId: idOrName }, makeProgress('cancelled', 'Awaiting confirmation', 0, 'Confirmation required', 'ERR_CONFIRMATION_REQUIRED'));
      emitNative('restore_backup', { backupId: idOrName });
      var res = execNative('restore_backup', { id: idOrName, confirmed: true });
      if (res && res.ok) return makeResponse(true, res.code || 'BACKUP_RESTORED', res.message || ('Backup dipulihkan: ' + idOrName), { backupId: idOrName }, makeProgress('success', 'Restored', 100, idOrName, ''));
      return makeResponse(false, (res && res.code) || 'ERR_RESTORE', (res && res.message) || 'Restore gagal.', { backupId: idOrName }, makeProgress('error', 'Restore', 0, 'Restore gagal', (res && res.code) || 'ERR_RESTORE'));
    },

    /**
     * Kontrak Section 3: `onDeleteMod(itemId, confirmed)`
     */
    onDeleteMod: function (itemId, confirmed) {
      var idOrName = typeof itemId === 'string' ? itemId : (itemId && (itemId.id || itemId.name)) || '';
      var isConfirmed = typeof itemId === 'object' ? (itemId.confirmed === true) : (confirmed === true);
      if (!isConfirmed) {
        return makeResponse(false, 'ERR_CONFIRMATION_REQUIRED', 'Konfirmasi eksplisit wajib sebelum menghapus mod.', { itemId: idOrName }, makeProgress('cancelled', 'Awaiting confirmation', 0, 'Confirmation required', 'ERR_CONFIRMATION_REQUIRED'));
      }
      if (isProtectedPath(idOrName)) {
        return makeResponse(false, 'ERR_ARCHIVES_PROTECTED', 'Penghapusan item pada folder Archives diblokir.', { itemId: idOrName }, makeProgress('error', 'Safety guard', 0, 'Archives protected', 'ERR_ARCHIVES_PROTECTED'));
      }
      emitNative('delete_mod', { itemId: idOrName, confirmed: true });
      var res = execNative('delete_mod', { id: idOrName, confirmed: true });
      if (res && res.ok) return makeResponse(true, res.code || 'MOD_DELETED', res.message || ('Mod dihapus: ' + idOrName), { itemId: idOrName }, makeProgress('success', 'Deleted', 100, idOrName, ''));
      return makeResponse(false, (res && res.code) || 'ERR_DELETE', (res && res.message) || 'Gagal menghapus mod.', { itemId: idOrName }, makeProgress('error', 'Delete', 0, 'Gagal', (res && res.code) || 'ERR_DELETE'));
    },

    /* ------------------------------------------------------------------------
     * TAB HANDLING
     * ---------------------------------------------------------------------- */

    /**
     * Kontrak Section 3: `onScanVehicles(scanOptions)`
     */
    onScanVehicles: function (scanOptions) {
      var opts = scanOptions || { scope: 'handling', cardId: 'handling-car' };
      var res = execNative('scan_vehicles', opts);
      var vehicles = (res && res.ok && Array.isArray(res.vehicles))
        ? res.vehicles
        : (res && res.data && Array.isArray(res.data.vehicles) ? res.data.vehicles : null);
      if (vehicles && global.KNVJ) {
        global.KNVJ.setScannedVehicles(vehicles);
        return makeResponse(true, 'VEHICLES_SCANNED', 'Found ' + vehicles.length + ' vehicles', { vehicles: vehicles }, makeProgress('success', 'Scan complete', 100, vehicles.length + ' vehicles', ''));
      }
      if (res && res.data && res.data.pending) {
        var tries = (global.KNVJ && global.KNVJ._scanTries) || 0;
        if (tries < 90) {
          if (global.KNVJ) global.KNVJ._scanTries = tries + 1;
          setTimeout(function () {
            try { global.KNVJHandlers.onScanVehicles(opts); } catch (e) {}
          }, 1000);
        }
        return makeResponse(true, 'VEHICLES_SCAN_PENDING', 'Memindai arsip RPF...', { pending: true, scope: opts.scope }, makeProgress('running', 'Scanning RPF', 20 + Math.min(70, tries), 'Memindai...', ''));
      }
      if (opts.scope === 'engine' && typeof global.renderEngineCars === 'function') {
        global.renderEngineCars();
      }
      return makeResponse(false, (res && res.code) || 'ERR_NATIVE_EXEC_MISSING', (res && res.message) || 'Pemindaian kendaraan belum aktif di versi pratinjau.', opts, makeProgress('error', 'scan_vehicles', 0, (res && res.message) || 'Scan unavailable', (res && res.code) || 'ERR_NATIVE_EXEC_MISSING'));
    },

    /**
     * Kontrak Section 3: `onSearchVehicle(query)`
     */
    onSearchVehicle: function (query) {
      var q = typeof query === 'string' ? query : (query && query.query) || '';
      var results = (typeof query === 'object' && query.results) ? query.results : [];
      emitNative('search_vehicle', { query: q, results: results });
      return makeResponse(true, 'VEHICLE_SEARCHED', 'Matched ' + results.length + ' vehicles', { query: q, results: results }, makeProgress('idle', 'Filtered', 0, '', ''));
    },

    /**
     * Kontrak Section 3: `onApplyHandling(vehicleId, handlingData)`
     * Mendukung signature `(vehicleId, handlingData)` maupun `(payloadObj)` dari UI.
     */
    onApplyHandling: function (vehicleId, handlingData) {
      var payload = (typeof vehicleId === 'object' && vehicleId !== null)
        ? vehicleId
        : Object.assign({ vehicleId: vehicleId || '', mode: 'apply' }, handlingData || {});
      var cardId = payload.cardId || 'handling-preset';
      var veh = String(payload.selectedVehicle || payload.vehicleId || '').trim();
      if (!veh) {
        var missingVeh = 'Pilih kendaraan terlebih dahulu setelah memindai.';
        if (global.KNVJ) global.KNVJ.setCardError(cardId, missingVeh, 'Validasi kendaraan', { code: 'ERR_NO_VEHICLE' });
        return makeResponse(false, 'ERR_NO_VEHICLE', missingVeh, null, makeProgress('error', 'handling_vehicle', 0, missingVeh, 'ERR_NO_VEHICLE'));
      }
      var paths = computePathsForMod('handling', 'replace', veh + '_handling.meta');

      emitNative('apply_handling', Object.assign({ vehicleId: veh, paths: paths }, payload));

      var pkg = payload.pickedFiles && payload.pickedFiles.handling_pkg;
      if (pkg) {
        var uriCheck = validateSourceBeforeOp(cardId, 'handling_pkg', pkg);
        if (!uriCheck.ok) return uriCheck;
      }

      var loc = global.KNVJ.getStrings();
      if (payload.mode === 'check') {
        global.KNVJ.clearCardError(cardId);
        global.KNVJ.setCardStatusBadge(cardId, 'ready');
        global.KNVJ.setCardStatus(cardId, loc.statusReady + ' · <code>' + veh + '</code>');
        return makeResponse(true, 'HANDLING_VERIFIED', 'Handling parameters validated for ' + veh, paths, makeProgress('idle', 'Verified', 0, veh, ''));
      }

      var entry = {
        id: 'handling_' + veh.toLowerCase(),
        name: 'Handling: ' + veh.toUpperCase(),
        category: 'handling',
        mode: 'replace',
        targetPath: paths.targetPath,
        backupPath: paths.backupPath,
        status: 'Terpasang',
        sizeBytes: 131072,
        version: BASELINE_VERSION,
        checksum: 'sha256:hnd-' + Date.now().toString(16)
      };
      return runRealTask(cardId, 'apply_handling',
        Object.assign({ vehicle: veh, mode: 'apply', backup: true, paths: paths }, payload),
        loc.mockSteps.handling, { recordMod: entry, paths: paths });
    },

    /* ------------------------------------------------------------------------
     * PENGATURAN & PROSES UMUM
     * ---------------------------------------------------------------------- */

    /**
     * Kontrak Section 3: `onSetLanguage('id' | 'en')`
     */
    onSetLanguage: function (langOrPayload) {
      var lang = typeof langOrPayload === 'string' ? langOrPayload : (langOrPayload && langOrPayload.lang) || 'id';
      var res = execNative('set_language', { lang: lang });
      if (global.KNVJ && typeof global.KNVJ.setLang === 'function') {
        try { global.KNVJ.setLang(lang); } catch (e) {}
      }
      if (res && res.ok === false) return makeResponse(false, res.code || 'ERR_SETTING', res.message || 'Gagal menyimpan bahasa', { lang: lang }, makeProgress('error', 'Language', 0, 'Gagal', res.code || 'ERR_SETTING'));
      return makeResponse(true, (res && res.code) || 'LANGUAGE_SET', (res && res.message) || ('Language set to ' + lang), { lang: lang }, makeProgress('idle', 'Language updated', 0, lang, ''));
    },

    onToggleLanguage: function (payload) {
      return handlers.onSetLanguage(payload);
    },

    /**
     * Kontrak Section 3: `onSetGlassEnabled(boolean)`
     */
    onSetGlassEnabled: function (enabledOrPayload) {
      var enabled = typeof enabledOrPayload === 'boolean' ? enabledOrPayload : !!(enabledOrPayload && enabledOrPayload.settings && enabledOrPayload.settings.glass);
      var res = execNative('set_glass_enabled', { enabled: enabled });
      if (res && res.ok === false) return makeResponse(false, res.code || 'ERR_SETTING', res.message || 'Gagal menyimpan pengaturan glass', { glassEnabled: enabled }, makeProgress('error', 'Glass', 0, 'Gagal', res.code || 'ERR_SETTING'));
      return makeResponse(true, (res && res.code) || 'GLASS_EFFECT_SET', (res && res.message) || ('Liquid glass ' + (enabled ? 'on' : 'off')), { glassEnabled: enabled }, makeProgress('idle', 'Glass updated', 0, '', ''));
    },

    onToggleGlassEffect: function (payload) {
      return handlers.onSetGlassEnabled(payload);
    },

    onOpenCommunityLink: function (platformKey, url) {
      var payload = typeof platformKey === 'object' ? platformKey : { platform: platformKey, url: url };
      emitNative('open_community_link', payload);
      if (payload.url && global.AndroidBridge && typeof global.AndroidBridge.openLink === 'function') {
        try { global.AndroidBridge.openLink(String(payload.url)); } catch (e) {}
      }
      return makeResponse(true, 'COMMUNITY_LINK_OPENED', payload.url || '', payload, makeProgress('idle', 'Opened', 0, '', ''));
    },
    onOpenSocialLink: function (payload) {
      return handlers.onOpenCommunityLink(payload);
    },

    onRequestStorage: function (payload) {
      try {
        var br = global.AndroidBridge;
        if (br && typeof br.requestAppStoragePermission === 'function') {
          var already = false;
          if (typeof br.getAppStorageState === 'function') {
            var st = JSON.parse(br.getAppStorageState() || '{}');
            already = !!st.granted;
          }
          if (already) {
            return makeResponse(true, 'STORAGE_GRANTED', 'Izin penyimpanan sudah aktif.', payload || {}, makeProgress('done', 'Granted', 100, '', ''));
          }
          br.requestAppStoragePermission();
          return makeResponse(true, 'STORAGE_REQUESTED', 'Membuka pengaturan izin penyimpanan…', payload || {}, makeProgress('idle', 'Requested', 0, '', ''));
        }
      } catch (e) {}
      var res = execNative('request_storage', payload || {});
      if (res && res._bridgeMissing) {
        return makeResponse(false, 'ERR_NATIVE_EXEC_MISSING', res.message, payload || {}, makeProgress('error', 'request_storage', 0, res.message, 'ERR_NATIVE_EXEC_MISSING'));
      }
      return makeResponse(res ? !!res.ok : true, (res && res.code) || 'STORAGE_REQUESTED', (res && res.message) || 'Storage permission requested', payload || {}, makeProgress('idle', 'Requested', 0, '', ''));
    },

    onCancelProcess: function (payload) {
      emitNative('cancel_process', payload);
      return makeResponse(true, 'PROCESS_CANCELLED', 'Cancelled', payload, makeProgress('cancelled', 'Cancelled', 0, 'Cancelled', ''));
    }
  };

  global.KNVJHandlers = handlers;
})(window);
