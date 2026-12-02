(function () {
  // 1. Light / Dark Mode dengan localStorage
  var savedTheme = localStorage.getItem('pk_theme');
  if (savedTheme === 'dark') {
    document.body.classList.remove('theme-light');
    document.body.classList.add('theme-dark');
  }

  var themeBtn = document.getElementById('theme-toggle-btn');
  var themeLabel = document.getElementById('theme-label');

  function syncThemeButton() {
    if (!themeBtn) return;
    var isDark = document.body.classList.contains('theme-dark');
    themeBtn.setAttribute('aria-pressed', isDark ? 'true' : 'false');
    themeBtn.setAttribute('aria-label', isDark ? 'Ganti ke mode terang' : 'Ganti ke mode gelap');
    if (themeLabel) {
      themeLabel.textContent = isDark ? 'Mode Terang' : 'Mode Gelap';
    }
  }

  syncThemeButton();
  if (themeBtn) {
    themeBtn.addEventListener('click', function () {
      var isDark = document.body.classList.contains('theme-dark');
      document.body.classList.toggle('theme-dark', !isDark);
      document.body.classList.toggle('theme-light', isDark);
      localStorage.setItem('pk_theme', isDark ? 'light' : 'dark');
      syncThemeButton();
    });
  }

  // 2. Mobile Drawer + Escape + Pengembalian Fokus
  var drawer = document.getElementById('sidebar-drawer');
  var backdrop = document.getElementById('mobile-backdrop');
  var openDrawerBtn = document.getElementById('open-drawer-btn');
  var closeDrawerBtn = document.getElementById('close-drawer-btn');

  function openDrawer() {
    if (!drawer) return;
    drawer.classList.add('open');
    if (backdrop) backdrop.classList.remove('hidden');
    if (openDrawerBtn) openDrawerBtn.setAttribute('aria-expanded', 'true');
    if (closeDrawerBtn) closeDrawerBtn.focus();
  }

  function closeDrawer() {
    if (!drawer || !drawer.classList.contains('open')) return;
    drawer.classList.remove('open');
    if (backdrop) backdrop.classList.add('hidden');
    if (openDrawerBtn) {
      openDrawerBtn.setAttribute('aria-expanded', 'false');
      openDrawerBtn.focus();
    }
  }

  if (openDrawerBtn) openDrawerBtn.addEventListener('click', openDrawer);
  if (closeDrawerBtn) closeDrawerBtn.addEventListener('click', closeDrawer);
  if (backdrop) backdrop.addEventListener('click', closeDrawer);

  // 3. Notifikasi Popover
  var notifBtn = document.getElementById('notif-btn');
  var notifPopover = document.getElementById('notif-popover');
  var closeNotifBtn = document.getElementById('close-notif-btn');

  function closeNotif() {
    if (!notifPopover || notifPopover.classList.contains('hidden')) return;
    notifPopover.classList.add('hidden');
    if (notifBtn) {
      notifBtn.setAttribute('aria-expanded', 'false');
      notifBtn.focus();
    }
  }

  if (notifBtn && notifPopover) {
    notifBtn.addEventListener('click', function () {
      var opening = notifPopover.classList.contains('hidden');
      notifPopover.classList.toggle('hidden', !opening);
      notifBtn.setAttribute('aria-expanded', opening ? 'true' : 'false');
    });
  }
  if (closeNotifBtn) closeNotifBtn.addEventListener('click', closeNotif);

  document.addEventListener('keydown', function (e) {
    if (e.key === 'Escape') {
      closeNotif();
      closeDrawer();
    }
  });

  // 4. Dashboard: Kalender klik tanggal & Highlight grafik batang
  var calDetail = document.getElementById('calendar-detail');
  document.querySelectorAll('.cal-day-btn').forEach(function (btn) {
    btn.addEventListener('click', function () {
      if (calDetail) {
        calDetail.textContent = btn.getAttribute('data-date') + ': ' + btn.getAttribute('data-detail');
      }
    });
  });

  document.querySelectorAll('.bar-legend-btn').forEach(function (btn) {
    btn.addEventListener('click', function () {
      var target = btn.getAttribute('data-bar');
      ['tetap', 'kontrak', 'magang'].forEach(function (k) {
        var bar = document.getElementById('bar-' + k);
        if (bar) bar.setAttribute('opacity', k === target ? '1' : '0.35');
      });
    });
  });

  // 5. Presensi Harian: Jam real-time + Jeda + Tabs Metode + GPS + QR Auto-Refresh
  var clockEl = document.getElementById('live-clock');
  var pauseClockBtn = document.getElementById('pause-clock-btn');
  var clockPaused = false;

  if (clockEl) {
    setInterval(function () {
      if (clockPaused) return;
      var now = new Date();
      var hh = String(now.getHours()).padStart(2, '0');
      var mm = String(now.getMinutes()).padStart(2, '0');
      var ss = String(now.getSeconds()).padStart(2, '0');
      clockEl.textContent = hh + ':' + mm + ':' + ss;
    }, 1000);
  }
  if (pauseClockBtn) {
    pauseClockBtn.addEventListener('click', function () {
      clockPaused = !clockPaused;
      pauseClockBtn.textContent = clockPaused ? 'Lanjutkan Jam' : 'Jeda Jam';
    });
  }

  var metodeInput = document.getElementById('metode-input');
  document.querySelectorAll('.tab-btn[data-method]').forEach(function (tab) {
    tab.addEventListener('click', function () {
      var selected = tab.getAttribute('data-method');
      if (metodeInput) metodeInput.value = selected;
      document.querySelectorAll('.tab-btn[data-method]').forEach(function (t) {
        var isActive = t.getAttribute('data-method') === selected;
        t.classList.toggle('active', isActive);
        t.setAttribute('aria-selected', isActive ? 'true' : 'false');
      });
      ['GPS', 'QR', 'WFH'].forEach(function (m) {
        var panel = document.getElementById('panel-' + m);
        if (panel) panel.classList.toggle('hidden', m !== selected);
      });
    });
  });

  // GPS Simulasi & Geolocation Browser
  var latInput = document.getElementById('lat-input');
  var lonInput = document.getElementById('lon-input');
  var gpsDot = document.getElementById('gps-user-dot');
  var gpsStatus = document.getElementById('gps-status-text');
  var gpsInBtn = document.getElementById('gps-in-btn');
  var gpsOutBtn = document.getElementById('gps-out-btn');
  var gpsBrowserBtn = document.getElementById('gps-browser-btn');

  if (gpsInBtn && latInput && lonInput) {
    gpsInBtn.addEventListener('click', function () {
      var baseLat = parseFloat(gpsInBtn.getAttribute('data-lat'));
      var baseLon = parseFloat(gpsInBtn.getAttribute('data-lon'));
      latInput.value = (baseLat + 0.00025).toFixed(6);
      lonInput.value = (baseLon + 0.00018).toFixed(6);
      if (gpsDot) gpsDot.setAttribute('cx', '212');
      if (gpsStatus) {
        gpsStatus.textContent = 'Posisi simulasi di dalam radius kantor (~34m). Siap Check-In.';
        gpsStatus.style.color = '#15803D';
      }
    });
  }

  if (gpsOutBtn && latInput && lonInput) {
    gpsOutBtn.addEventListener('click', function () {
      var baseLat = parseFloat(gpsOutBtn.getAttribute('data-lat'));
      var baseLon = parseFloat(gpsOutBtn.getAttribute('data-lon'));
      latInput.value = (baseLat + 0.0032).toFixed(6);
      lonInput.value = (baseLon + 0.0032).toFixed(6);
      if (gpsDot) gpsDot.setAttribute('cx', '345');
      if (gpsStatus) {
        gpsStatus.textContent = 'Posisi simulasi di luar radius kantor (~500m). Check-In akan ditolak.';
        gpsStatus.style.color = '#BE123C';
      }
    });
  }

  if (gpsBrowserBtn && navigator.geolocation && latInput && lonInput) {
    gpsBrowserBtn.addEventListener('click', function () {
      if (gpsStatus) gpsStatus.textContent = 'Mengambil koordinat GPS perangkat...';
      navigator.geolocation.getCurrentPosition(
        function (pos) {
          latInput.value = pos.coords.latitude.toFixed(6);
          lonInput.value = pos.coords.longitude.toFixed(6);
          if (gpsStatus) {
            gpsStatus.textContent = 'Koordinat perangkat terdeteksi: ' + latInput.value + ', ' + lonInput.value;
            gpsStatus.style.color = '#4E437D';
          }
        },
        function () {
          if (gpsStatus) {
            gpsStatus.textContent = 'Izin lokasi ditolak browser. Gunakan tombol simulasi radius untuk demo.';
            gpsStatus.style.color = '#BE123C';
          }
        }
      );
    });
  }

  // QR Dinamis Auto-Refresh (/api/qr/current)
  var qrImg = document.getElementById('qr-image');
  var qrTokenBadge = document.getElementById('qr-token-text');
  var qrCountdown = document.getElementById('qr-countdown');
  var qrCopyBtn = document.getElementById('qr-copy-btn');
  var qrInput = document.getElementById('qr-token-input');

  function fetchLatestQr() {
    if (!qrImg) return;
    fetch('/api/qr/current')
      .then(function (res) { return res.json(); })
      .then(function (data) {
        if (qrImg && data.qrImageBase64) qrImg.src = data.qrImageBase64;
        if (qrTokenBadge && data.token) qrTokenBadge.textContent = data.token;
        if (qrCountdown && typeof data.sisaDetik === 'number') qrCountdown.textContent = data.sisaDetik + ' detik';
      })
      .catch(function () { /* tetap pakai kode terakhir */ });
  }

  if (qrImg) {
    setInterval(function () {
      if (!qrCountdown) return;
      var current = parseInt(qrCountdown.textContent, 10);
      if (isNaN(current) || current <= 1) {
        fetchLatestQr();
      } else {
        qrCountdown.textContent = (current - 1) + ' detik';
      }
    }, 1000);
  }

  if (qrCopyBtn && qrTokenBadge && qrInput) {
    qrCopyBtn.addEventListener('click', function () {
      qrInput.value = qrTokenBadge.textContent.trim();
      qrInput.focus();
    });
  }

  // 6. Halaman Rekap: Simulasi Tunjangan & Potongan Real-Time (/api/simulasi-tunjangan)
  var simTipe = document.getElementById('sim-tipe');
  var simShift = document.getElementById('sim-shift');
  var simMenit = document.getElementById('sim-menit');
  var simMenitLabel = document.getElementById('sim-menit-label');

  function updateSimulasiTunjangan() {
    if (!simTipe || !simShift || !simMenit) return;
    var menit = simMenit.value;
    if (simMenitLabel) simMenitLabel.textContent = menit + ' menit';

    fetch('/api/simulasi-tunjangan?tipe=' + encodeURIComponent(simTipe.value)
        + '&shift=' + encodeURIComponent(simShift.value)
        + '&menit=' + encodeURIComponent(menit))
      .then(function (r) { return r.json(); })
      .then(function (d) {
        var elTunj = document.getElementById('sim-res-tunjangan');
        var elPot = document.getElementById('sim-res-potongan');
        var elWfh = document.getElementById('sim-res-wfh');
        var elStat = document.getElementById('sim-res-status');
        if (elTunj) elTunj.textContent = d.tunjanganKehadiran;
        if (elPot) elPot.textContent = d.potonganTerlambat;
        if (elWfh) elWfh.textContent = d.hakWfhDanCuti;
        if (elStat) elStat.textContent = d.statusKehadiran;
      })
      .catch(function () {});
  }

  if (simTipe) simTipe.addEventListener('change', updateSimulasiTunjangan);
  if (simShift) simShift.addEventListener('change', updateSimulasiTunjangan);
  if (simMenit) simMenit.addEventListener('input', updateSimulasiTunjangan);

  // 7. Halaman Login: Quick Demo Buttons
  document.querySelectorAll('.demo-login-btn').forEach(function (btn) {
    btn.addEventListener('click', function () {
      var emailField = document.getElementById('username');
      var passField = document.getElementById('password');
      var form = document.getElementById('login-form');
      if (emailField && passField && form) {
        emailField.value = btn.getAttribute('data-email');
        passField.value = 'password123';
        form.submit();
      }
    });
  });

  // 8. Pratinjau file saat upload foto profil
  var fileInput = document.getElementById('foto-upload-input');
  var fileNameLabel = document.getElementById('foto-upload-name');
  if (fileInput && fileNameLabel) {
    fileInput.addEventListener('change', function () {
      if (fileInput.files && fileInput.files[0]) {
        fileNameLabel.textContent = 'File dipilih: ' + fileInput.files[0].name;
      }
    });
  }
})();
