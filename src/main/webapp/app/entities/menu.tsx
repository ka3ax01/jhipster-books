import React from 'react';

import { useLibraryAccess } from 'app/modules/my-library/access';
import MenuItem from 'app/shared/layout/menus/menu-item';

const EntitiesMenu = () => {
  const { isAdmin, canUseLibrary } = useLibraryAccess();
  return (
    <>
      {canUseLibrary && (
        <>
          <MenuItem icon="asterisk" to="/my/library">
            My library
          </MenuItem>
          <MenuItem icon="asterisk" to="/my/shelves">
            My shelves
          </MenuItem>
        </>
      )}
      {isAdmin && (
        <>
          <MenuItem icon="asterisk" to="/library-entry">
            All library entries
          </MenuItem>
          <MenuItem icon="asterisk" to="/shelf">
            All shelves
          </MenuItem>
        </>
      )}
      {/* jhipster-needle-add-entity-to-menu - JHipster will add entities to the menu here */}
    </>
  );
};

export default EntitiesMenu;
