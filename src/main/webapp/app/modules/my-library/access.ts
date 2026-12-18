import { useAppSelector } from 'app/config/store';
import { hasAnyAuthority } from 'app/shared/auth/private-route';
import { Authority } from 'app/shared/jhipster/constants';

export const useLibraryAccess = () => {
  const { isAuthenticated, account } = useAppSelector(state => state.authentication);
  return {
    isAdmin: isAuthenticated && hasAnyAuthority(account.authorities, [Authority.ADMIN]),
    canUseLibrary: isAuthenticated && hasAnyAuthority(account.authorities, [Authority.ADMIN, Authority.USER]),
  };
};
