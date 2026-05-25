import { useState } from 'react';
import DashboardPage from './DashboardPage';
import NavBar from './NavBar';

export default function App() {
  const [activeTab, setActiveTab] = useState('ingestion');

  return (
    <>
      <NavBar activeTab={activeTab} onTabChange={setActiveTab} />
      <DashboardPage activeTab={activeTab} />
    </>
  );
}
