import { Outlet } from 'react-router-dom';
import Header from '../components/common/Header';
import Navbar from '../components/common/Navbar';
import Footer from '../components/common/Footer';

export default function MainLayout() {
  return (
    <div className="public-theme flex flex-col min-h-screen">
      <Header />
      <Navbar />
      <main className="site-background flex-grow min-h-screen">
        <Outlet />
      </main>
      <Footer />
    </div>
  );
}
