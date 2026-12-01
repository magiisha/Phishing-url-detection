import { useState, useEffect, useCallback } from "react";
import { ShieldCheck, ShieldAlert, LockKeyhole } from "lucide-react";
import "./App.css";

const API_BASE = "http://localhost:8080/api/v1";

function App() {
  const [activePage, setActivePage] = useState("dashboard");
  const [url, setUrl] = useState("");
  const [scanResult, setScanResult] = useState(null);
  const [isScanning, setIsScanning] = useState(false);
  const [error, setError] = useState("");
  const [stats, setStats] = useState(null);
  const [threats, setThreats] = useState([]);
  const [chain, setChain] = useState([]);
  const [validation, setValidation] = useState(null);
  const [scanHistory, setScanHistory] = useState([]);
  const [historyLoading, setHistoryLoading] = useState(false);

  const loadBlockchainData = useCallback(async () => {
    try {
      const [statsRes, threatsRes, chainRes, validateRes] =
        await Promise.all([
          fetch(`${API_BASE}/blockchain/stats`),
          fetch(`${API_BASE}/blockchain/threats`),
          fetch(`${API_BASE}/blockchain/chain`),
          fetch(`${API_BASE}/blockchain/validate`),
        ]);

      if (
        !statsRes.ok ||
        !threatsRes.ok ||
        !chainRes.ok ||
        !validateRes.ok
      ) {
        throw new Error("Unable to load blockchain information.");
      }

      const [statsData, threatsData, chainData, validateData] =
        await Promise.all([
          statsRes.json(),
          threatsRes.json(),
          chainRes.json(),
          validateRes.json(),
        ]);

      setStats(statsData);
      setThreats(Array.isArray(threatsData) ? threatsData : []);
      setChain(Array.isArray(chainData) ? chainData : []);
      setValidation(validateData);
    } catch (err) {
      setError(
        `Could not load blockchain data: ${err.message}. Check that the backend is running.`
      );
    }
  }, []);

  const loadScanHistory = useCallback(async () => {
    setHistoryLoading(true);

    try {
      const response = await fetch(`${API_BASE}/history`);

      if (!response.ok) {
        throw new Error(
          `Request failed with status ${response.status}`
        );
      }

      const data = await response.json();

      setScanHistory(Array.isArray(data) ? data : []);
    } catch (err) {
      setError(`Could not load scan history: ${err.message}`);
    } finally {
      setHistoryLoading(false);
    }
  }, []);

  useEffect(() => {
    loadBlockchainData();
    loadScanHistory();
  }, [loadBlockchainData, loadScanHistory]);

  const runScan = async () => {
    const targetUrl = url.trim();

    if (!targetUrl) {
      setError("Please enter a URL.");
      return;
    }

    setIsScanning(true);
    setError("");
    setScanResult(null);

    try {
      const response = await fetch(`${API_BASE}/scan`, {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify({ url: targetUrl }),
      });

      const data = await response.json().catch(() => ({}));

      if (!response.ok) {
        throw new Error(
          data.message || `Request failed with status ${response.status}`
        );
      }

      setScanResult(data);

      await Promise.all([
        loadBlockchainData(),
        loadScanHistory(),
      ]);
    } catch (err) {
      setError(
        `Scan failed: ${err.message}. Check the backend and CORS configuration.`
      );
    } finally {
      setIsScanning(false);
    }
  };

  const prediction = (result) =>
    result?.prediction ||
    (result?.status === "PHISHING_DETECTED"
      ? "PHISHING"
      : result?.status === "SAFE"
        ? "LEGITIMATE"
        : result?.status || "UNKNOWN");

  const isPhishing = (result) =>
    prediction(result).toUpperCase().includes("PHISHING");

  const formatProbability = (value) => {
    const number = Number(value);

    return Number.isFinite(number)
      ? `${number.toFixed(2)}%`
      : "N/A";
  };

  const totalThreats =
    stats?.threatCount ?? threats.length;

  const chainLength =
    stats?.chainLength ?? chain.length;

  const integrityValid =
    validation?.valid ?? stats?.integrityValid ?? false;

  const legitimateScans = scanHistory.filter(
    (item) =>
      String(item.prediction || "").toUpperCase() === "LEGITIMATE"
  ).length;

  const phishingScans = scanHistory.filter(
    (item) =>
      String(item.prediction || "").toUpperCase() === "PHISHING"
  ).length;

  return (
    <div className="app">
      <aside className="sidebar">
        <div className="logo">
          <div className="logo-icon">🛡️</div>

          <div>
            <h2>PhishGuard</h2>
            <span>AI Security</span>
          </div>
        </div>

        <nav className="navigation">
          {[
            ["dashboard", "▣", "Dashboard"],
            ["scanner", "⌕", "URL Scanner"],
            ["ledger", "◈", "Threat Ledger"],
            ["history", "◷", "Scan History"],
            ["about", "ⓘ", "About"],
          ].map(([page, icon, label]) => (
            <button
              key={page}
              className={`nav-item ${
                activePage === page ? "active" : ""
              }`}
              onClick={() => setActivePage(page)}
            >
              <span>{icon}</span>
              {label}
            </button>
          ))}
        </nav>

        <div className="sidebar-bottom">
          <div className="security-status">
            <span className="status-dot"></span>
            {integrityValid
              ? "Blockchain Verified"
              : "Verification Pending"}
          </div>
        </div>
      </aside>

      <main className="main-content">
        <header className="header">
          <div>
            <p className="small-title">SECURITY OVERVIEW</p>

            <h1>
              {{
                dashboard: "Dashboard",
                scanner: "URL Scanner",
                ledger: "Threat Ledger",
                history: "Scan History",
                about: "About",
              }[activePage]}
            </h1>
          </div>

          <div className="header-status">
            <span className="status-dot"></span>
            Backend Connected
          </div>
        </header>

        {error && (
          <div className="error-message" role="alert">
            {error}
            <button onClick={() => setError("")}>
              Dismiss
            </button>
          </div>
        )}

        {/* DASHBOARD */}

        {activePage === "dashboard" && (
          <>
            <section className="welcome">
              <p className="small-title">
                REAL-TIME PROTECTION
              </p>

              <h2>
                Detect phishing threats
                <br />
                before they reach you.
              </h2>

              <p className="description">
                Random Forest detection with blockchain-backed
                threat records.
              </p>

              <button
                className="primary-button"
                onClick={() => setActivePage("scanner")}
              >
                Start URL Scan →
              </button>
            </section>

            <section className="stats">
              <div className="stat-card">
                <span className="stat-label">
                  BLOCKCHAIN LENGTH
                </span>

                <strong>{chainLength}</strong>

                <p>Total blocks, including genesis</p>
              </div>

              <div className="stat-card">
                <span className="stat-label">
                  RECORDED THREATS
                </span>

                <strong>{totalThreats}</strong>

                <p>Threat records in the backend ledger</p>
              </div>

              <div className="stat-card">
                <span className="stat-label">
                  CHAIN INTEGRITY
                </span>

                <strong>
                  {integrityValid ? "Valid" : "Unverified"}
                </strong>

                <p>
                  {integrityValid
                    ? "Blockchain validation passed"
                    : "Check backend validation"}
                </p>
              </div>
            </section>

            <section className="activity">
              <div className="section-header">
                <div>
                  <p className="small-title">
                    BLOCKCHAIN RECORDS
                  </p>

                  <h2>Recent Threats</h2>
                </div>

                <button
                  className="secondary-button"
                  onClick={loadBlockchainData}
                >
                  Refresh
                </button>
              </div>

              {threats.length === 0 ? (
                <div className="empty-state">
                  <h3>No threat records returned</h3>
                  <p>
                    New threat records will appear here.
                  </p>
                </div>
              ) : (
                <div className="activity-list">
                  {threats
                    .slice()
                    .reverse()
                    .slice(0, 6)
                    .map((item) => (
                      <div
                        className="activity-row"
                        key={item.hash || item.index}
                      >
                        <span className="badge badge-danger">
                          {item.prediction}
                        </span>

                        <span className="activity-url">
                          {item.url}
                        </span>

                        <span className="activity-time">
                          Block #{item.index}
                        </span>
                      </div>
                    ))}
                </div>
              )}
            </section>
          </>
        )}

        {/* URL SCANNER */}

        {activePage === "scanner" && (
          <section className="scanner-page">
            <div className="scanner-intro">
              <p className="small-title">
                RANDOM FOREST ANALYSIS
              </p>

              <h2>Scan a suspicious URL</h2>

              <p>
                Submit a URL to your Spring Boot phishing-detection API.
              </p>
            </div>

            <div className="scanner-card">
              <label htmlFor="url">WEBSITE URL</label>

              <div className="url-input-row">
                <input
                  id="url"
                  type="text"
                  placeholder="https://example.com"
                  value={url}
                  onChange={(event) =>
                    setUrl(event.target.value)
                  }
                  onKeyDown={(event) => {
                    if (event.key === "Enter") runScan();
                  }}
                />

                <button
                  className="primary-button"
                  onClick={runScan}
                  disabled={isScanning}
                >
                  {isScanning
                    ? "Scanning…"
                    : "🔍 Scan URL"}
                </button>
              </div>

              {scanResult && (
                <div className="scan-result">
                  <div
                      className={`result-header ${
                        isPhishing(scanResult)
                          ? "result-phishing"
                          : "result-legitimate"
                      }`}
                    >
                      <div className="result-shield">
                        {isPhishing(scanResult) ? (
                          <ShieldAlert size={48} strokeWidth={2.2} />
                        ) : (
                          <ShieldCheck size={48} strokeWidth={2.2} />
                        )}

                        {!isPhishing(scanResult) && (
                          <LockKeyhole
                            size={20}
                            strokeWidth={2.5}
                            className="result-lock"
                          />
                        )}
                      </div>

                      <div>
                        <p className="small-title">
                          BACKEND SCAN RESULT
                        </p>

                        <h3>
                          {isPhishing(scanResult)
                            ? "Danger Detected!"
                            : "Secure Connection"}
                        </h3>

                        <span className="result-status-badge">
                          {isPhishing(scanResult)
                            ? "⚠ PHISHING"
                            : "✓ LEGITIMATE"}
                        </span>
                      </div>
                    </div>

                  <div className="result-url">
                    {scanResult.url || url}
                  </div>

                  <p className="result-message">
                    {scanResult.message}
                  </p>

                  <div className="result-details">
                    <div>
                      <span>PREDICTION</span>
                      <strong>
                        {prediction(scanResult)}
                      </strong>
                    </div>

                    <div>
                      <span>PHISHING PROBABILITY</span>
                      <strong>
                        {formatProbability(
                          scanResult.phishingProbability
                        )}
                      </strong>
                    </div>

                    <div>
                      <span>MODEL</span>
                      <strong>
                        {scanResult.modelName || "Backend model"}
                      </strong>
                    </div>
                  </div>

                  {scanResult.features && (
                    <details>
                      <summary>
                        View extracted URL features
                      </summary>

                      <pre className="feature-json">
                        {JSON.stringify(
                          scanResult.features,
                          null,
                          2
                        )}
                      </pre>
                    </details>
                  )}

                  <p className="scanner-hint">
                    {scanResult.message ||
                      "See backend response for recording details."}
                  </p>
                </div>
              )}

              <p className="scanner-hint">
                Predictions come from the backend; they are not
                independent confirmation that a URL is malicious.
              </p>
            </div>
          </section>
        )}

        {/* THREAT LEDGER */}

        {activePage === "ledger" && (
          <section className="scanner-page">
            <div className="scanner-intro">
              <p className="small-title">
                PERSISTENT BLOCKCHAIN
              </p>

              <h2>Threat Ledger</h2>

              <p>
                Records retrieved directly from your Spring Boot backend.
              </p>

              <button
                className="secondary-button"
                onClick={loadBlockchainData}
              >
                Refresh Ledger
              </button>
            </div>

            <div className="stats">
              <div className="stat-card">
                <span className="stat-label">
                  TOTAL BLOCKS
                </span>

                <strong>{chainLength}</strong>
              </div>

              <div className="stat-card">
                <span className="stat-label">
                  THREAT RECORDS
                </span>

                <strong>{totalThreats}</strong>
              </div>

              <div className="stat-card">
                <span className="stat-label">
                  INTEGRITY
                </span>

                <strong>
                  {integrityValid ? "Valid" : "Unverified"}
                </strong>
              </div>
            </div>

            {threats.length === 0 ? (
              <div className="empty-state">
                <h3>No threat records found</h3>
              </div>
            ) : (
              <div className="activity-list">
                {threats
                  .slice()
                  .reverse()
                  .map((item) => (
                    <div
                      className="activity-row"
                      key={item.hash || item.index}
                    >
                      <span className="badge badge-danger">
                        {item.prediction}
                      </span>

                      <span className="activity-url">
                        {item.url}
                        <br />
                        <small>Hash: {item.hash}</small>
                      </span>

                      <span className="activity-time">
                        Block #{item.index}
                      </span>
                    </div>
                  ))}
              </div>
            )}

            <h3>Blockchain integrity</h3>

            <p>
              {integrityValid
                ? "The backend reports that blockchain integrity is valid."
                : "Integrity is unverified. Refresh and check the backend."}
            </p>
          </section>
        )}

        {/* SCAN HISTORY */}

        {activePage === "history" && (
          <section className="scanner-page">
            <div className="scanner-intro">
              <p className="small-title">ALL URL SCANS</p>

              <h2>Scan History</h2>

              <p>
                Review legitimate and phishing predictions saved by
                the backend.
              </p>

              <button
                className="secondary-button"
                onClick={loadScanHistory}
                disabled={historyLoading}
              >
                {historyLoading
                  ? "Refreshing…"
                  : "Refresh History"}
              </button>
            </div>

            <section className="stats">
              <div className="stat-card">
                <span className="stat-label">
                  TOTAL SCANS
                </span>

                <strong>{scanHistory.length}</strong>
              </div>

              <div className="stat-card">
                <span className="stat-label">
                  LEGITIMATE PREDICTIONS
                </span>

                <strong>{legitimateScans}</strong>
              </div>

              <div className="stat-card">
                <span className="stat-label">
                  PHISHING PREDICTIONS
                </span>

                <strong>{phishingScans}</strong>
              </div>
            </section>

            {historyLoading && scanHistory.length === 0 ? (
              <div className="empty-state">
                <h3>Loading scan history…</h3>
              </div>
            ) : scanHistory.length === 0 ? (
              <div className="empty-state">
                <h3>No scan history yet</h3>

                <p>
                  Scan a URL to have its result saved here.
                </p>

                <button
                  className="primary-button"
                  onClick={() => setActivePage("scanner")}
                >
                  Scan a URL
                </button>
              </div>
            ) : (
              <div className="activity-list">
                {scanHistory
                  .slice()
                  .reverse()
                  .map((item) => {
                    const isPhishingRecord =
                      String(item.prediction || "").toUpperCase() ===
                      "PHISHING";

                    const timestamp = item.timestamp
                      ? new Date(item.timestamp).toLocaleString()
                      : "Time unavailable";

                    return (
                      <div
                        className="activity-row"
                        key={item.id}
                      >
                        <span
                          className={`badge ${
                            isPhishingRecord
                              ? "badge-danger"
                              : "badge-safe"
                          }`}
                        >
                          {item.prediction || "UNKNOWN"}
                        </span>

                        <span className="activity-url">
                          {item.url}
                          <br />

                          <small>
                            Phishing probability:{" "}
                            {formatProbability(
                              item.phishingProbability
                            )}
                          </small>
                        </span>

                        <span className="activity-time">
                          {timestamp}
                        </span>
                      </div>
                    );
                  })}
              </div>
            )}
          </section>
        )}

        {/* ABOUT */}

        {activePage === "about" && (
          <section className="page-placeholder">
            <h2>About PhishGuard</h2>

            <p>
              PhishGuard combines a Random Forest URL-classification
              model with a persistent hash-linked blockchain ledger
              for recording predicted threats.
            </p>

            <p>
              Model accuracy on the current test dataset: 84.54%.
              This is a dataset-level metric, not a guarantee for
              any individual URL.
            </p>

            <p>
              Blockchain integrity:{" "}
              <strong>
                {integrityValid ? "Valid" : "Unverified"}
              </strong>
            </p>

            <p>Total blocks: {chainLength}</p>
            <p>Recorded threats: {totalThreats}</p>
          </section>
        )}
      </main>
    </div>
  );
}

export default App;