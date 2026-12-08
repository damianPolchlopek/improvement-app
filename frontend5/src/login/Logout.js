import { redirect } from 'react-router-dom';

import { queryClient } from '../utils/REST';
import REST from '../utils/REST';
import { clearTokens } from './Authentication';

export async function action() {
  try {
    // Backend usuwa httpOnly cookies
    await REST.logoutUser();
  } catch {
    // Nawet jeśli request się nie powiedzie, czyścimy lokalny stan
  }

  clearTokens();
  queryClient.clear();

  return redirect('/login');
}

// GET /logout (np. telefon przeładował kartę zostawioną na tym adresie po wylogowaniu
// w tle): trasa nie ma widoku, więc bez loadera zostawała pusta strona. Kończymy
// wylogowanie tak samo jak akcja i przechodzimy na /login.
export const loader = action;
