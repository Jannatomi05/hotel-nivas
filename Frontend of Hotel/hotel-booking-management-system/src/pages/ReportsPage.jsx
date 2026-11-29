import { useEffect, useState } from "react";
import { apiGet } from "../api/client.js";

function nightsBetween(a, b) {
  if (!a || !b) return 0;
  const days = Math.round((new Date(b) - new Date(a)) / 86400000);
  return Number.isFinite(days) && days > 0 ? days : 0;
}

export default function ReportsPage() {
  const [bookings, setBookings] = useState([]);
  const [payments, setPayments] = useState([]);
  const [rooms, setRooms] = useState([]);
  const [maintenance, setMaintenance] = useState([]);
  const [statuses, setStatuses] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  async function loadData() {
    setLoading(true);
    setError("");
    try {
      const [b, p, r, m, s] = await Promise.all([
        apiGet("/bookings").catch(() => []),
        apiGet("/payments").catch(() => []),
        apiGet("/rooms").catch(() => []),
        apiGet("/maintenance").catch(() => []),
        apiGet("/room-statuses").catch(() => []),
      ]);
      setBookings(Array.isArray(b) ? b : []);
      setPayments(Array.isArray(p) ? p : []);
      setRooms(Array.isArray(r) ? r : []);
      setMaintenance(Array.isArray(m) ? m : []);
      setStatuses(Array.isArray(s) ? s : []);
    } catch (e) {
      setError("Failed to fetch analytics data: " + e.message);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadData();
  }, []);

  const statusName = (id) => (statuses.find((s) => s.statusId === id) || {}).statusName || "";
  const occupied = rooms.filter((r) => statusName(r.statusId).toLowerCase() === "occupied").length;
  const available = rooms.filter((r) => statusName(r.statusId).toLowerCase() === "available").length;
  const inMaintenance = rooms.filter((r) => statusName(r.statusId).toLowerCase().includes("maintenance")).length;
  const occupancy = rooms.length ? Math.round((occupied / rooms.length) * 100) : 0;

  const totalReceived = payments.reduce((sum, p) => sum + Number(p.amount || 0), 0);

  // Payments by method
  const byMethod = {};
  payments.forEach((p) => {
    const m = p.method || "Cash";
    byMethod[m] = (byMethod[m] || 0) + Number(p.amount || 0);
  });

  // Outstanding balances calculation
  const outstanding = bookings
    .filter((b) => b.status !== "CANCELLED")
    .map((b) => {
      const nights = nightsBetween(b.checkIn, b.checkOut);
      const rate = Number(b.nightlyRate || 0);
      const total = nights * rate;
      const paid = payments
        .filter((p) => String(p.bookingId) === String(b.bookingId))
        .reduce((sum, p) => sum + Number(p.amount || 0), 0);
      return {
        bookingId: b.bookingId,
        guestId: b.guestId,
        roomId: b.roomId,
        checkIn: b.checkIn,
        checkOut: b.checkOut,
        total,
        paid,
        due: Math.max(0, total - paid),
      };
    })
    .filter((o) => o.due > 0);

  const totalOutstandingDue = outstanding.reduce((s, o) => s + o.due, 0);
  const openMaintenance = maintenance.filter((m) => (m.status || "").toLowerCase() !== "resolved");

  return (
    <div className="reports-page fade-up">
      {/* Header Toolbar */}
      <div className="crud-header-wrap">
        <div>
          <h1 className="page-title">Executive Analytics & Reports</h1>
          <p className="section-subtitle">
            Hotel occupancy, live revenue streams, receivables, and operational maintenance.
          </p>
        </div>

        <div className="crud-header-actions">
          <button
            type="button"
            className="btn btn-outline"
            onClick={loadData}
            disabled={loading}
          >
            {loading ? "Refreshing..." : "🔄 Refresh Data"}
          </button>
        </div>
      </div>

      {error && (
        <div className="error-box" style={{ display: "flex", justifyContent: "space-between" }}>
          <span>⚠️ {error}</span>
          <button type="button" className="alert-close" onClick={() => setError("")}>✕</button>
        </div>
      )}

      {/* 4 High-Impact KPI Summary Cards */}
      <div className="admin-kpi-grid">
        {/* KPI 1: Occupancy */}
        <div className="admin-kpi-card card">
          <div className="admin-kpi-top">
            <span className="admin-kpi-label">ROOM OCCUPANCY</span>
            <div className="admin-kpi-icon-wrap bg-blue">🏨</div>
          </div>
          <div className="admin-kpi-value">{occupancy}%</div>
          <div className="progress-bar-wrap">
            <div className="progress-fill bg-blue-fill" style={{ width: `${Math.min(100, occupancy)}%` }} />
          </div>
          <div className="admin-kpi-sub">
            <strong>{occupied}</strong> occupied of {rooms.length} total rooms
          </div>
        </div>

        {/* KPI 2: Total Revenue */}
        <div className="admin-kpi-card card">
          <div className="admin-kpi-top">
            <span className="admin-kpi-label">TOTAL REVENUE (PAID)</span>
            <div className="admin-kpi-icon-wrap bg-green">💳</div>
          </div>
          <div className="admin-kpi-value" style={{ color: "var(--success)" }}>
            ৳{totalReceived.toLocaleString()}
          </div>
          <div className="progress-bar-wrap">
            <div className="progress-fill bg-green-fill" style={{ width: "100%" }} />
          </div>
          <div className="admin-kpi-sub">
            Collected across <strong>{payments.length}</strong> payment transactions
          </div>
        </div>

        {/* KPI 3: Outstanding Receivables */}
        <div className="admin-kpi-card card">
          <div className="admin-kpi-top">
            <span className="admin-kpi-label">OUTSTANDING BALANCE</span>
            <div className="admin-kpi-icon-wrap bg-amber">🧾</div>
          </div>
          <div
            className="admin-kpi-value"
            style={{ color: totalOutstandingDue > 0 ? "var(--warning)" : "var(--success)" }}
          >
            ৳{totalOutstandingDue.toLocaleString()}
          </div>
          <div className="progress-bar-wrap">
            <div
              className="progress-fill bg-amber-fill"
              style={{
                width: `${totalReceived + totalOutstandingDue > 0
                  ? Math.round((totalOutstandingDue / (totalReceived + totalOutstandingDue)) * 100)
                  : 0}%`,
              }}
            />
          </div>
          <div className="admin-kpi-sub">
            Pending across <strong>{outstanding.length}</strong> active bookings
          </div>
        </div>

        {/* KPI 4: Maintenance Tickets */}
        <div className="admin-kpi-card card">
          <div className="admin-kpi-top">
            <span className="admin-kpi-label">ACTIVE MAINTENANCE</span>
            <div className="admin-kpi-icon-wrap bg-red">🛠️</div>
          </div>
          <div
            className="admin-kpi-value"
            style={{ color: openMaintenance.length > 0 ? "var(--danger)" : "var(--success)" }}
          >
            {openMaintenance.length}
          </div>
          <div className="progress-bar-wrap">
            <div
              className="progress-fill bg-red-fill"
              style={{ width: `${Math.min(100, openMaintenance.length * 25)}%` }}
            />
          </div>
          <div className="admin-kpi-sub">
            {openMaintenance.length === 0
              ? "All rooms in pristine condition"
              : `${openMaintenance.length} ticket(s) requiring technician`}
          </div>
        </div>
      </div>

      {/* Analytics Midsection: Payment Breakdown & Room Inventory */}
      <div className="reports-analytics-grid">
        {/* Payment Methods Breakdown */}
        <div className="card reports-panel-card">
          <div className="panel-card-header">
            <h3>💳 Revenue Collection by Payment Method</h3>
            <span className="panel-badge">{payments.length} Payments</span>
          </div>

          {Object.keys(byMethod).length === 0 ? (
            <div className="empty-banner" style={{ padding: 30 }}>
              <p>No payment records found yet.</p>
            </div>
          ) : (
            <div className="payment-methods-list">
              {Object.keys(byMethod).map((m) => {
                const amt = byMethod[m];
                const pct = totalReceived > 0 ? Math.round((amt / totalReceived) * 100) : 0;
                const icon = m.toLowerCase().includes("cash")
                  ? "💵"
                  : m.toLowerCase().includes("card") || m.toLowerCase().includes("visa")
                  ? "💳"
                  : m.toLowerCase().includes("bkash") || m.toLowerCase().includes("mobile")
                  ? "📱"
                  : "🏦";

                return (
                  <div key={m} className="method-stat-row">
                    <div className="method-top">
                      <div className="method-label-group">
                        <span className="method-icon">{icon}</span>
                        <strong className="method-name">{m}</strong>
                      </div>
                      <div className="method-values">
                        <span className="method-amount">৳{amt.toLocaleString()}</span>
                        <span className="method-pct">{pct}%</span>
                      </div>
                    </div>
                    <div className="progress-bar-wrap">
                      <div
                        className="progress-fill"
                        style={{
                          width: `${pct}%`,
                          background: "var(--primary)",
                        }}
                      />
                    </div>
                  </div>
                );
              })}
            </div>
          )}
        </div>

        {/* Room Inventory Status Overview */}
        <div className="card reports-panel-card">
          <div className="panel-card-header">
            <h3>🚪 Room Fleet & Housekeeping Status</h3>
            <span className="panel-badge">{rooms.length} Total Rooms</span>
          </div>

          <div className="room-fleet-stats">
            <div className="fleet-stat-box bg-green-light">
              <span className="fleet-num">{available || (rooms.length - occupied - inMaintenance)}</span>
              <span className="fleet-lbl">Available</span>
            </div>
            <div className="fleet-stat-box bg-blue-light">
              <span className="fleet-num">{occupied}</span>
              <span className="fleet-lbl">Occupied</span>
            </div>
            <div className="fleet-stat-box bg-amber-light">
              <span className="fleet-num">{inMaintenance}</span>
              <span className="fleet-lbl">Maintenance</span>
            </div>
          </div>

          <div className="fleet-detail-list">
            <div className="fleet-row">
              <span>Overall Fleet Capacity</span>
              <strong>{rooms.length} Rooms</strong>
            </div>
            <div className="fleet-row">
              <span>Current Occupancy Efficiency</span>
              <strong style={{ color: occupancy > 50 ? "var(--success)" : "var(--primary)" }}>
                {occupancy}%
              </strong>
            </div>
            <div className="fleet-row">
              <span>Ready for Immediate Guest Check-in</span>
              <strong style={{ color: "var(--success)" }}>
                {available || (rooms.length - occupied - inMaintenance)} Rooms
              </strong>
            </div>
          </div>
        </div>
      </div>

      {/* Outstanding Balances Table */}
      <div className="card reports-section-card" style={{ marginTop: 24 }}>
        <div className="panel-card-header">
          <div>
            <h3>🧾 Unsettled Guest Balances (Receivables)</h3>
            <p className="panel-card-sub">
              Bookings where guest checkout or stay charges have not been paid in full.
            </p>
          </div>
          <span className="badge badge-warning">
            Total Due: ৳{totalOutstandingDue.toLocaleString()}
          </span>
        </div>

        {outstanding.length === 0 ? (
          <div className="empty-banner" style={{ padding: "30px 20px" }}>
            <div className="empty-icon">✅</div>
            <h4>All Bookings Settled</h4>
            <p>There are no outstanding balances or unpaid customer accounts right now.</p>
          </div>
        ) : (
          <div className="table-wrap crud-table-wrap">
            <table className="crud-table">
              <thead>
                <tr>
                  <th>Booking ID</th>
                  <th>Guest ID</th>
                  <th>Room ID</th>
                  <th>Stay Dates</th>
                  <th>Room Charge</th>
                  <th>Paid Amount</th>
                  <th style={{ textAlign: "right" }}>Outstanding Due</th>
                </tr>
              </thead>
              <tbody>
                {outstanding.map((o) => (
                  <tr key={o.bookingId}>
                    <td>
                      <span className="booking-hash">#{o.bookingId}</span>
                    </td>
                    <td>
                      <span className="num-pill">Guest #{o.guestId}</span>
                    </td>
                    <td>Room {o.roomId}</td>
                    <td>
                      {o.checkIn} ➔ {o.checkOut}
                    </td>
                    <td>৳{o.total}</td>
                    <td style={{ color: "var(--success)" }}>৳{o.paid}</td>
                    <td style={{ textAlign: "right" }}>
                      <span className="badge badge-danger" style={{ fontSize: 13, fontWeight: 800 }}>
                        ৳{o.due}
                      </span>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {/* Open Maintenance Issues */}
      <div className="card reports-section-card" style={{ marginTop: 24 }}>
        <div className="panel-card-header">
          <div>
            <h3>🛠️ Maintenance Operations & Engineering Log</h3>
            <p className="panel-card-sub">
              Active repair requests and issues reported by guests or housekeeping.
            </p>
          </div>
          <span className="badge badge-danger">{openMaintenance.length} Open Issues</span>
        </div>

        {openMaintenance.length === 0 ? (
          <div className="empty-banner" style={{ padding: "30px 20px" }}>
            <div className="empty-icon">🌟</div>
            <h4>No Pending Maintenance Issues</h4>
            <p>All hotel rooms and facilities are currently operating normally.</p>
          </div>
        ) : (
          <div className="table-wrap crud-table-wrap">
            <table className="crud-table">
              <thead>
                <tr>
                  <th style={{ width: 80 }}>Ticket #</th>
                  <th>Room</th>
                  <th>Reported Issue</th>
                  <th>Date Logged</th>
                  <th style={{ textAlign: "right" }}>Status</th>
                </tr>
              </thead>
              <tbody>
                {openMaintenance.map((m) => (
                  <tr key={m.maintenanceId}>
                    <td>
                      <span className="num-pill">#{m.maintenanceId}</span>
                    </td>
                    <td>
                      <strong>Room {m.roomId}</strong>
                    </td>
                    <td>{m.issueDescription}</td>
                    <td>{m.reportedDate || "Recent"}</td>
                    <td style={{ textAlign: "right" }}>
                      <span className="badge badge-warning">{m.status || "Pending"}</span>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
}
