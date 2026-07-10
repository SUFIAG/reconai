import { redirect } from 'next/navigation';

export default function Home() {
  // Redirect to login page - authentication check will happen there
  redirect('/login');
}
