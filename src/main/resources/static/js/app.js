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

  // 5. Jam real-time + Tabs Metode Presensi
  var clockEl = document.getElementById('live-clock');

  function tickClock() {
    if (!clockEl) return;
    var now = new Date();
    var hh = String(now.getHours()).padStart(2, '0');
    var mm = String(now.getMinutes()).padStart(2, '0');
    var ss = String(now.getSeconds()).padStart(2, '0');
    clockEl.textContent = hh + ':' + mm + ':' + ss;
  }

  if (clockEl) {
    tickClock();
    setInterval(tickClock, 1000);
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
      if (selected !== 'QR') {
        stopQrCamera();
      }
    });
  });

  // 6. Lokasi GPS Perangkat Asli + Haversine Visual
  var gpsPanel = document.getElementById('panel-GPS');
  var latInput = document.getElementById('lat-input');
  var lonInput = document.getElementById('lon-input');
  var gpsDot = document.getElementById('gps-user-dot');
  var gpsStatus = document.getElementById('gps-status-text');
  var gpsRefreshBtn = document.getElementById('gps-refresh-btn');

  function haversineMeters(lat1, lon1, lat2, lon2) {
    var R = 6371000;
    var toRad = function (deg) { return deg * Math.PI / 180; };
    var dLat = toRad(lat2 - lat1);
    var dLon = toRad(lon2 - lon1);
    var a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
      + Math.cos(toRad(lat1)) * Math.cos(toRad(lat2))
      * Math.sin(dLon / 2) * Math.sin(dLon / 2);
    return Math.round(R * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a)));
  }

  function requestRealLocation() {
    if (!gpsPanel || !latInput || !lonInput) return;
    if (!navigator.geolocation) {
      if (gpsStatus) {
        gpsStatus.textContent = 'Browser tidak mendukung GPS. Gunakan metode Kode QR atau WFH.';
        gpsStatus.style.color = '#BE123C';
      }
      return;
    }
    if (gpsStatus) {
      gpsStatus.textContent = 'Mengambil koordinat GPS perangkat...';
      gpsStatus.style.color = 'var(--text-secondary)';
    }
    navigator.geolocation.getCurrentPosition(
      function (pos) {
        var lat = pos.coords.latitude;
        var lon = pos.coords.longitude;
        latInput.value = lat.toFixed(6);
        lonInput.value = lon.toFixed(6);

        var kLat = parseFloat(gpsPanel.getAttribute('data-kantor-lat'));
        var kLon = parseFloat(gpsPanel.getAttribute('data-kantor-lon'));
        var maxRadius = parseInt(gpsPanel.getAttribute('data-kantor-radius'), 10) || 100;
        var dist = haversineMeters(lat, lon, kLat, kLon);
        var inside = dist <= maxRadius;

        if (gpsDot) {
          gpsDot.style.opacity = '1';
          gpsDot.setAttribute('cx', inside ? '212' : '335');
          gpsDot.setAttribute('fill', inside ? '#15803D' : '#BE123C');
        }
        if (gpsStatus) {
          gpsStatus.textContent = inside
            ? 'Dalam radius kantor (' + dist + 'm dari batas ' + maxRadius + 'm). Siap Check-In.'
            : 'Di luar radius kantor (' + dist + 'm dari batas ' + maxRadius + 'm).';
          gpsStatus.style.color = inside ? '#15803D' : '#BE123C';
        }
      },
      function () {
        if (gpsStatus) {
          gpsStatus.textContent = 'Izin lokasi GPS ditolak atau tidak tersedia. Aktifkan izin lokasi browser atau gunakan Kode QR / WFH.';
          gpsStatus.style.color = '#BE123C';
        }
      },
      { enableHighAccuracy: true, timeout: 10000 }
    );
  }

  if (gpsPanel) {
    requestRealLocation();
  }
  if (gpsRefreshBtn) {
    gpsRefreshBtn.addEventListener('click', requestRealLocation);
  }

  // 7. Pemindai Kamera QR (Karyawan), Unggah Gambar QR & Auto-Refresh Layar QR (Admin HR)
  var qrScanBtn = document.getElementById('qr-scan-btn');
  var qrStopScanBtn = document.getElementById('qr-stop-scan-btn');
  var qrUploadBtn = document.getElementById('qr-upload-btn');
  var qrFileInput = document.getElementById('qr-file-input');
  var qrCamBox = document.getElementById('qr-camera-box');
  var qrVideo = document.getElementById('qr-video');
  var qrScanStatus = document.getElementById('qr-scan-status');
  var qrInput = document.getElementById('qr-token-input');
  var qrMediaStream = null;
  var qrScanTimer = null;
  var qrCanvas = null;

  function setQrStatus(message, tone) {
    if (!qrScanStatus) return;
    qrScanStatus.textContent = message;
    qrScanStatus.classList.remove('hidden');
    if (tone === 'success') {
      qrScanStatus.style.color = '#15803D';
    } else if (tone === 'error') {
      qrScanStatus.style.color = '#BE123C';
    } else {
      qrScanStatus.style.color = 'var(--text-secondary)';
    }
  }

  function getCsrfToken() {
    var input = document.querySelector('input[name="_csrf"]');
    return input ? input.value : '';
  }

  function decodeQrBlob(blob, filename) {
    var formData = new FormData();
    formData.append('file', blob, filename || 'qr.jpg');
    var headers = {};
    var csrfToken = getCsrfToken();
    if (csrfToken) {
      headers['X-CSRF-TOKEN'] = csrfToken;
    }
    return fetch('/api/qr/decode', {
      method: 'POST',
      headers: headers,
      body: formData
    }).then(function (res) {
      if (!res.ok) {
        throw new Error('HTTP ' + res.status);
      }
      return res.json();
    });
  }

  function stopQrCamera() {
    if (qrScanTimer) {
      clearInterval(qrScanTimer);
      qrScanTimer = null;
    }
    if (qrMediaStream) {
      qrMediaStream.getTracks().forEach(function (t) { t.stop(); });
      qrMediaStream = null;
    }
    if (qrCamBox) qrCamBox.classList.add('hidden');
    if (qrStopScanBtn) qrStopScanBtn.classList.add('hidden');
    if (qrScanBtn) qrScanBtn.classList.remove('hidden');
  }

  if (qrScanBtn && qrVideo) {
    qrScanBtn.addEventListener('click', function () {
      if (!navigator.mediaDevices || !navigator.mediaDevices.getUserMedia) {
        setQrStatus('Kamera tidak tersedia di perangkat ini. Unggah gambar QR atau ketik kode secara manual.', 'error');
        return;
      }
      navigator.mediaDevices.getUserMedia({ video: { facingMode: 'environment' } })
        .then(function (stream) {
          qrMediaStream = stream;
          qrVideo.srcObject = stream;
          qrVideo.play();
          if (qrCamBox) qrCamBox.classList.remove('hidden');
          if (qrStopScanBtn) qrStopScanBtn.classList.remove('hidden');
          qrScanBtn.classList.add('hidden');

          if ('BarcodeDetector' in window) {
            var detector = new window.BarcodeDetector({ formats: ['qr_code'] });
            setQrStatus('Arahkan kamera ke gambar kode QR...', 'info');
            qrScanTimer = setInterval(function () {
              detector.detect(qrVideo).then(function (codes) {
                if (codes && codes.length > 0 && qrInput) {
                  qrInput.value = codes[0].rawValue;
                  setQrStatus('Kode QR terdeteksi: ' + codes[0].rawValue, 'success');
                  stopQrCamera();
                }
              }).catch(function () {});
            }, 500);
          } else {
            var inFlight = false;
            setQrStatus('Arahkan kamera ke gambar kode QR...', 'info');
            qrScanTimer = setInterval(function () {
              if (inFlight || qrVideo.readyState < 2 || !qrVideo.videoWidth || !qrVideo.videoHeight) {
                return;
              }
              if (!qrCanvas) {
                qrCanvas = document.createElement('canvas');
              }
              var maxWidth = 640;
              var scale = qrVideo.videoWidth > maxWidth ? (maxWidth / qrVideo.videoWidth) : 1;
              qrCanvas.width = Math.round(qrVideo.videoWidth * scale);
              qrCanvas.height = Math.round(qrVideo.videoHeight * scale);
              var ctx = qrCanvas.getContext('2d');
              if (!ctx) return;
              ctx.drawImage(qrVideo, 0, 0, qrCanvas.width, qrCanvas.height);

              inFlight = true;
              qrCanvas.toBlob(function (blob) {
                if (!blob) {
                  inFlight = false;
                  return;
                }
                decodeQrBlob(blob, 'frame.jpg')
                  .then(function (data) {
                    if (data && data.found && data.code && qrInput) {
                      qrInput.value = data.code;
                      setQrStatus('Kode QR terdeteksi: ' + data.code, 'success');
                      stopQrCamera();
                    }
                  })
                  .catch(function () {})
                  .finally(function () {
                    inFlight = false;
                  });
              }, 'image/jpeg', 0.75);
            }, 900);
          }
        })
        .catch(function () {
          setQrStatus('Izin kamera ditolak. Silakan unggah gambar QR atau masukkan kode secara manual.', 'error');
        });
    });
  }
  if (qrStopScanBtn) {
    qrStopScanBtn.addEventListener('click', stopQrCamera);
  }
  if (qrUploadBtn && qrFileInput) {
    qrUploadBtn.addEventListener('click', function () {
      qrFileInput.click();
    });
    qrFileInput.addEventListener('change', function () {
      if (!qrFileInput.files || !qrFileInput.files[0]) return;
      var file = qrFileInput.files[0];
      setQrStatus('Memindai gambar QR...', 'info');
      decodeQrBlob(file, file.name)
        .then(function (data) {
          if (data && data.found && data.code && qrInput) {
            qrInput.value = data.code;
            setQrStatus('Kode QR terdeteksi: ' + data.code, 'success');
          } else {
            setQrStatus((data && data.message) || 'Kode QR tidak terbaca pada gambar tersebut.', 'error');
          }
        })
        .catch(function () {
          setQrStatus('Gagal memindai gambar QR. Pastikan file berupa gambar JPG atau PNG.', 'error');
        })
        .finally(function () {
          qrFileInput.value = '';
        });
    });
  }

  var qrImg = document.getElementById('qr-image');
  var qrTokenBadge = document.getElementById('qr-token-text');
  var qrCountdown = document.getElementById('qr-countdown');

  function fetchLatestQr() {
    if (!qrImg) return;
    fetch('/api/qr/current')
      .then(function (res) { return res.json(); })
      .then(function (data) {
        if (qrImg && data.qrImageBase64) qrImg.src = data.qrImageBase64;
        if (qrTokenBadge && data.token) qrTokenBadge.textContent = data.token;
        if (qrCountdown && typeof data.sisaDetik === 'number') qrCountdown.textContent = data.sisaDetik + ' detik';
      })
      .catch(function () {});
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

  // 8. Kalkulator Kebijakan Kehadiran (/api/simulasi-tunjangan)
  var simTipe = document.getElementById('sim-tipe');
  var simShift = document.getElementById('sim-shift');
  var simMenit = document.getElementById('sim-menit');
  var simMenitLabel = document.getElementById('sim-menit-label');

  function updateKebijakanCalculator() {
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

  if (simTipe) simTipe.addEventListener('change', updateKebijakanCalculator);
  if (simShift) simShift.addEventListener('change', updateKebijakanCalculator);
  if (simMenit) simMenit.addEventListener('input', updateKebijakanCalculator);

  // 9. Pratinjau nama file saat upload foto profil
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
