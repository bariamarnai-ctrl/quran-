(function () {
  "use strict";

  const cfg = window.AL_QURAN_RELEASE_CONFIG || {};
  let currentLang = "bn";

  function isSafeHttpsUrl(value) {
    if (typeof value !== "string" || !value.trim()) return false;
    try {
      const parsed = new URL(value.trim());
      return parsed.protocol === "https:";
    } catch (_) {
      return false;
    }
  }

  function setText(id, value) {
    const el = document.getElementById(id);
    if (el) el.textContent = value;
  }

  function renderLanguage(lang) {
    currentLang = lang === "en" ? "en" : "bn";
    document.documentElement.lang = currentLang;

    document.querySelectorAll("[data-lang]").forEach((el) => {
      el.classList.toggle("hidden", el.getAttribute("data-lang") !== currentLang);
    });

    const bnBtn = document.getElementById("lang-bn");
    const enBtn = document.getElementById("lang-en");
    if (bnBtn) {
      bnBtn.classList.toggle("active", currentLang === "bn");
      bnBtn.setAttribute("aria-pressed", String(currentLang === "bn"));
    }
    if (enBtn) {
      enBtn.classList.toggle("active", currentLang === "en");
      enBtn.setAttribute("aria-pressed", String(currentLang === "en"));
    }

    renderReleaseInfo();
    renderChangelog();
  }

  function renderReleaseInfo() {
    const isBn = currentLang === "bn";
    const pendingText = isBn ? "রিলিজ আপলোডের অপেক্ষায়" : "Pending owner release upload";

    setText("meta-version", `${cfg.versionName || "1.0.0"} (code ${cfg.versionCode || 1})`);
    setText("hero-version-pill", `v${cfg.versionName || "1.0.0"}`);
    setText("meta-package", cfg.applicationId || "com.aistudio.alqurandigital.kqzmpn");
    setText("meta-android", cfg.minAndroid || "Android 7.0 (API 24)");
    setText("meta-date", cfg.releaseDate && cfg.releaseDate.trim() ? cfg.releaseDate.trim() : pendingText);
    setText("meta-size", cfg.fileSizeLabel && cfg.fileSizeLabel.trim() ? cfg.fileSizeLabel.trim() : pendingText);

    const shaEl = document.getElementById("sha256-value");
    const copyBtn = document.getElementById("copy-sha256");
    const hasSha = typeof cfg.sha256 === "string" && /^[a-fA-F0-9]{64}$/.test(cfg.sha256.trim());
    if (shaEl) {
      shaEl.textContent = hasSha
        ? cfg.sha256.trim().toLowerCase()
        : (isBn ? "GitHub Releases-এ APK আপলোড করার পর SHA-256 যোগ হবে" : "SHA-256 will appear once the signed APK is uploaded to GitHub Releases");
    }
    if (copyBtn) {
      copyBtn.disabled = !hasSha;
      copyBtn.classList.toggle("hidden", !hasSha);
    }

    const apkOk = isSafeHttpsUrl(cfg.apkDownloadUrl);
    const releasesOk = isSafeHttpsUrl(cfg.githubReleasesPageUrl);

    const primaryBtn = document.getElementById("download-apk-btn");
    const heroBtn = document.getElementById("hero-download-btn");
    const fallbackBox = document.getElementById("download-fallback");
    const releasesBtn = document.getElementById("github-releases-btn");

    [primaryBtn, heroBtn].forEach((btn) => {
      if (!btn) return;
      if (apkOk) {
        btn.setAttribute("href", cfg.apkDownloadUrl.trim());
        btn.setAttribute("aria-disabled", "false");
        btn.setAttribute("rel", "noopener noreferrer");
      } else {
        btn.setAttribute("href", "#download");
        btn.setAttribute("aria-disabled", "true");
        btn.removeAttribute("rel");
      }
    });

    if (fallbackBox) {
      fallbackBox.classList.toggle("hidden", apkOk);
    }

    if (releasesBtn) {
      if (releasesOk) {
        releasesBtn.setAttribute("href", cfg.githubReleasesPageUrl.trim());
        releasesBtn.setAttribute("rel", "noopener noreferrer");
        releasesBtn.classList.remove("hidden");
      } else {
        releasesBtn.setAttribute("href", "#download");
        releasesBtn.classList.add("hidden");
      }
    }

    // Support contact rendering (safe textContent, https/mailto validation)
    const supportContainer = document.getElementById("support-contact-value");
    if (supportContainer) {
      supportContainer.textContent = "";
      const hasEmail = typeof cfg.supportEmail === "string" && /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(cfg.supportEmail.trim());
      const hasUrl = isSafeHttpsUrl(cfg.supportUrl);
      if (hasEmail) {
        const a = document.createElement("a");
        a.href = `mailto:${cfg.supportEmail.trim()}`;
        a.textContent = cfg.supportEmail.trim();
        supportContainer.appendChild(a);
      } else if (hasUrl) {
        const a = document.createElement("a");
        a.href = cfg.supportUrl.trim();
        a.rel = "noopener noreferrer";
        a.textContent = cfg.supportUrl.trim();
        supportContainer.appendChild(a);
      } else if (releasesOk) {
        const a = document.createElement("a");
        a.href = cfg.githubReleasesPageUrl.trim();
        a.rel = "noopener noreferrer";
        a.textContent = isBn ? "GitHub Releases / Issues" : "GitHub Releases / Issues";
        supportContainer.appendChild(a);
      } else {
        supportContainer.textContent = isBn
          ? "মালিক কর্তৃক সাপোর্ট ইমেইল বা GitHub লিংক এখনো config.js-এ যুক্ত করা হয়নি।"
          : "Public support email / GitHub link has not been configured yet in config.js.";
      }
    }
  }

  function renderChangelog() {
    const isBn = currentLang === "bn";
    const container = document.getElementById("changelog-container");
    if (!container) return;
    container.textContent = "";

    const items = Array.isArray(cfg.changelog) ? cfg.changelog : [];
    items.forEach((entry) => {
      const wrap = document.createElement("div");
      wrap.className = "card";
      wrap.style.marginBottom = "14px";

      const title = document.createElement("h3");
      title.style.margin = "0 0 4px";
      title.style.color = "#e5c65c";
      title.textContent = entry.version || "";
      wrap.appendChild(title);

      const dateEl = document.createElement("div");
      dateEl.style.fontSize = "0.85rem";
      dateEl.style.color = "#b8c9c1";
      dateEl.textContent = entry.date || "";
      wrap.appendChild(dateEl);

      const ul = document.createElement("ul");
      ul.className = "changelog-list";
      const list = isBn ? entry.highlightsBn : entry.highlightsEn;
      (Array.isArray(list) ? list : []).forEach((line) => {
        const li = document.createElement("li");
        li.textContent = line;
        ul.appendChild(li);
      });
      wrap.appendChild(ul);
      container.appendChild(wrap);
    });

    const prevContainer = document.getElementById("previous-releases-container");
    if (!prevContainer) return;
    prevContainer.textContent = "";
    const prev = Array.isArray(cfg.previousReleases) ? cfg.previousReleases : [];
    if (prev.length === 0) {
      const empty = document.createElement("div");
      empty.className = "empty-state";
      empty.textContent = isBn
        ? "এখনো কোনো পূর্ববর্তী পাবলিক রিলিজ নেই। ভবিষ্যতে নতুন versionCode প্রকাশ হলে আগের রিলিজগুলো এখানে তালিকাভুক্ত থাকবে।"
        : "No previous public releases yet. Older versions will be listed here after future versionCode updates.";
      prevContainer.appendChild(empty);
      return;
    }

    const table = document.createElement("table");
    table.className = "meta-table";
    prev.forEach((rel) => {
      const tr = document.createElement("tr");
      const th = document.createElement("th");
      th.textContent = `v${rel.version || "?"} (code ${rel.versionCode || "?"}) · ${rel.date || ""}`;
      const td = document.createElement("td");
      if (isSafeHttpsUrl(rel.url)) {
        const a = document.createElement("a");
        a.href = rel.url.trim();
        a.rel = "noopener noreferrer";
        a.textContent = isBn ? "ডাউনলোড (GitHub)" : "Download (GitHub)";
        td.appendChild(a);
      } else {
        td.textContent = isBn ? "লিংক নেই" : "No link";
      }
      tr.appendChild(th);
      tr.appendChild(td);
      table.appendChild(tr);
    });
    prevContainer.appendChild(table);
  }

  document.addEventListener("DOMContentLoaded", () => {
    const bnBtn = document.getElementById("lang-bn");
    const enBtn = document.getElementById("lang-en");
    if (bnBtn) bnBtn.addEventListener("click", () => renderLanguage("bn"));
    if (enBtn) enBtn.addEventListener("click", () => renderLanguage("en"));

    const copyBtn = document.getElementById("copy-sha256");
    if (copyBtn) {
      copyBtn.addEventListener("click", async () => {
        const sha = (cfg.sha256 || "").trim().toLowerCase();
        if (!sha) return;
        try {
          await navigator.clipboard.writeText(sha);
          copyBtn.textContent = currentLang === "bn" ? "কপি হয়েছে" : "Copied";
          setTimeout(() => {
            copyBtn.textContent = currentLang === "bn" ? "কপি" : "Copy";
          }, 1800);
        } catch (_) {
          copyBtn.textContent = currentLang === "bn" ? "ম্যানুয়ালি কপি করুন" : "Copy manually";
        }
      });
    }

    renderLanguage("bn");
  });
})();
