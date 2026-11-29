import { useEffect, useState } from "react";
import HomePage from "./pages/HomePage.jsx";
import LoginPage from "./pages/LoginPage.jsx";
import GuestProfilePage from "./pages/GuestProfilePage.jsx";
import GuestsPage from "./pages/GuestsPage.jsx";
import RoomsPage from "./pages/RoomsPage.jsx";
import BookingsPage from "./pages/BookingsPage.jsx";
import PaymentsPage from "./pages/PaymentsPage.jsx";
import ServicesPage from "./pages/ServicesPage.jsx";
import HousekeepingPage from "./pages/HousekeepingPage.jsx";
import MaintenancePage from "./pages/MaintenancePage.jsx";
import StaffPage from "./pages/StaffPage.jsx";
import ReportsPage from "./pages/ReportsPage.jsx";

const ALL_PAGES = [
  { key: "reports", label: "Dashboard & Analytics", icon: "📊", section: "OVERVIEW", component: ReportsPage },
  { key: "bookings", label: "Bookings", icon: "🛏️", section: "FRONT DESK", component: BookingsPage },
  { key: "guests", label: "Guests", icon: "👥", section: "FRONT DESK", component: GuestsPage },
  { key: "rooms", label: "Rooms & Suites", icon: "🚪", section: "FRONT DESK", component: RoomsPage },
  { key: "payments", label: "Payments & Invoices", icon: "💳", section: "FRONT DESK", component: PaymentsPage },
  { key: "services", label: "Hotel Services", icon: "🍽️", section: "OPERATIONS", component: ServicesPage },
  { key: "housekeeping", label: "Housekeeping Tasks", icon: "🧹", section: "OPERATIONS", component: HousekeepingPage },
  { key: "maintenance", label: "Maintenance Log", icon: "🔧", section: "OPERATIONS", component: MaintenancePage },
  { key: "staff", label: "Staff Management", icon: "👔", section: "ADMINISTRATION", component: StaffPage },
];

function pagesForRole(role) {
  if (role === "Housekeeping") {
    return ALL_PAGES.filter((p) => p.key === "housekeeping" || p.key === "maintenance");
  }
  if (role === "Receptionist") {
    return ALL_PAGES.filter((p) => p.key !== "staff" && p.key !== "reports");
  }
  if (role === "Manager") {
    return ALL_PAGES.filter((p) => p.key !== "staff");
  }
  return ALL_PAGES;
}

export default function App() {
  const [loading, setLoading] = useState(true);
  const [view, setView] = useState("home");
  const [staffUser, setStaffUser] = useState(null);
  const [guestUser, setGuestUser] = useState(null);
  const [page, setPage] = useState("guests");
  const [dark, setDark] = useState(() => localStorage.getItem("nivas_theme") === "dark");

  useEffect(() => {
    document.documentElement.setAttribute("data-theme", dark ? "dark" : "light");
    localStorage.setItem("nivas_theme", dark ? "dark" : "light");
  }, [dark]);

  useEffect(() => {
    const timer = setTimeout(() => setLoading(false), 900);
    try {
      const savedStaff = localStorage.getItem("nivas_user");
      if (savedStaff) setStaffUser(JSON.parse(savedStaff));
    } catch {
      localStorage.removeItem("nivas_user");
    }
    try {
      const savedGuest = localStorage.getItem("nivas_guest");
      if (savedGuest) setGuestUser(JSON.parse(savedGuest));
    } catch {
      localStorage.removeItem("nivas_guest");
    }
    return () => clearTimeout(timer);
  }, []);

  if (loading) {
    return (
      <div className="splash">
        <img className="splash-logo" src="/logo.png" alt="Hotel NIVAS" />
        <p className="splash-text">Please Wait...</p>
        <div className="spinner" />
      </div>
    );
  }

  function handleStaffLogin(u) {
    setStaffUser(u);
    localStorage.setItem("nivas_user", JSON.stringify(u));
    setView("dashboard");
    setPage(pagesForRole(u.role)[0].key);
  }

  function handleGuestLogin(g) {
    setGuestUser(g);
    localStorage.setItem("nivas_guest", JSON.stringify(g));
    setView("guest");
  }

  function updateGuest(g) {
    setGuestUser(g);
    localStorage.setItem("nivas_guest", JSON.stringify(g));
    try {
      const accounts = JSON.parse(localStorage.getItem("nivas_guest_accounts") || "[]");
      const updated = accounts.map((a) =>
        a.email && g.email && a.email.toLowerCase() === g.email.toLowerCase() ? { ...a, guestId: g.guestId } : a
      );
      localStorage.setItem("nivas_guest_accounts", JSON.stringify(updated));
    } catch {}
  }

  function handleStaffLogout() {
    localStorage.removeItem("nivas_user");
    setStaffUser(null);
    setView("home");
  }

  function handleGuestLogout() {
    localStorage.removeItem("nivas_guest");
    setGuestUser(null);
    setView("home");
  }

  if (view === "login" && !staffUser && !guestUser) {
    return <LoginPage onStaffLogin={handleStaffLogin} onGuestLogin={handleGuestLogin} onBack={() => setView("home")} />;
  }

  if (view === "guest" && guestUser) {
    return (
      <GuestProfilePage
        guest={guestUser}
        onBack={() => setView("home")}
        onLogout={handleGuestLogout}
        onGuestUpdated={updateGuest}
        dark={dark}
        onToggleTheme={() => setDark(!dark)}
      />
    );
  }

  if (view === "dashboard" && staffUser) {
    const pages = pagesForRole(staffUser.role);
    const currentPageObj = pages.find((p) => p.key === page) || pages[0];
    const Current = currentPageObj.component;

    // Group pages by section
    const sections = {};
    pages.forEach((p) => {
      const s = p.section || "OPERATIONS";
      if (!sections[s]) sections[s] = [];
      sections[s].push(p);
    });

    const roleBadgeClass =
      staffUser.role === "Admin"
        ? "role-gold"
        : staffUser.role === "Manager"
        ? "role-blue"
        : "role-green";

    const currentDateStr = new Date().toLocaleDateString("en-US", {
      weekday: "short",
      month: "short",
      day: "numeric",
      year: "numeric",
    });

    return (
      <div className="admin-layout">
        {/* Modern Luxury Admin Sidebar */}
        <aside className="admin-sidebar">
          {/* Brand Header */}
          <div className="admin-sidebar-header" onClick={() => setView("home")} title="Return to Hotel NIVAS website">
            <img src="/logo.png" alt="Hotel NIVAS" className="admin-sidebar-logo" />
            <div className="admin-brand-text">
              <span className="admin-brand-name">Hotel NIVAS</span>
              <span className="admin-brand-tag">HMS MANAGEMENT</span>
            </div>
          </div>

          {/* User Profile Card */}
          <div className="admin-staff-card">
            <div className="admin-avatar">
              {(staffUser.name || "S").slice(0, 2).toUpperCase()}
            </div>
            <div className="admin-staff-info">
              <span className="admin-staff-name">{staffUser.name}</span>
              <span className={`admin-role-badge ${roleBadgeClass}`}>
                {staffUser.role}
              </span>
            </div>
          </div>

          {/* Grouped Navigation */}
          <div className="admin-nav-scroll">
            {Object.keys(sections).map((secName) => (
              <div key={secName} className="admin-nav-group">
                <div className="admin-group-title">{secName}</div>
                {sections[secName].map((p) => (
                  <button
                    key={p.key}
                    type="button"
                    className={"admin-nav-link" + (page === p.key ? " active" : "")}
                    onClick={() => setPage(p.key)}
                  >
                    <span className="admin-nav-icon">{p.icon}</span>
                    <span className="admin-nav-label">{p.label}</span>
                  </button>
                ))}
              </div>
            ))}
          </div>

          {/* Sidebar Footer Controls */}
          <div className="admin-sidebar-footer">
            <button
              type="button"
              className="admin-footer-btn"
              onClick={() => setView("home")}
            >
              🌐 View Website
            </button>
            <button
              type="button"
              className="admin-footer-btn btn-logout"
              onClick={handleStaffLogout}
            >
              🚪 Logout
            </button>
          </div>
        </aside>

        {/* Main Content Pane */}
        <main className="admin-main">
          {/* Topbar */}
          <header className="admin-topbar">
            <div className="admin-topbar-left">
              <span className="admin-breadcrumb-root">Hotel NIVAS</span>
              <span className="admin-breadcrumb-sep">/</span>
              <span className="admin-breadcrumb-sec">{currentPageObj.section}</span>
              <span className="admin-breadcrumb-sep">/</span>
              <span className="admin-breadcrumb-current">{currentPageObj.label}</span>
            </div>

            <div className="admin-topbar-right">
              <div className="admin-status-indicator" title="Connected to local Spring Boot Backend">
                <span className="status-dot-pulse" />
                <span className="status-text">Backend Online</span>
              </div>

              <div className="admin-live-time">
                📅 {currentDateStr}
              </div>

              <button
                type="button"
                className="theme-btn"
                onClick={() => setDark(!dark)}
                title={dark ? "Switch to Light Mode" : "Switch to Dark Mode"}
              >
                {dark ? "☀️ Light" : "🌙 Dark"}
              </button>
            </div>
          </header>

          {/* Page Body */}
          <div className="admin-page-body">
            <Current />
          </div>
        </main>
      </div>
    );
  }

  const user = staffUser
    ? { ...staffUser, kind: "staff" }
    : guestUser
      ? { ...guestUser, kind: "guest" }
      : null;

  return (
    <HomePage
      onStaffLogin={() => setView("login")}
      dark={dark}
      onToggleTheme={() => setDark(!dark)}
      user={user}
      onGoProfile={() => setView(staffUser ? "dashboard" : "guest")}
      onGuestUpdated={updateGuest}
    />
  );
}
