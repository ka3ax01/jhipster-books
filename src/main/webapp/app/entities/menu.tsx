import React from 'react';
// eslint-disable-line

import MenuItem from 'app/shared/layout/menus/menu-item'; // eslint-disable-line

const EntitiesMenu = () => {
  return (
    <>
      {/* prettier-ignore */}
      <MenuItem icon="asterisk" to="/book">
        Book
      </MenuItem>
      <MenuItem icon="asterisk" to="/library-entry">
        Library Entry
      </MenuItem>
      <MenuItem icon="asterisk" to="/shelf">
        Shelf
      </MenuItem>
      <MenuItem icon="asterisk" to="/shelf-book">
        Shelf Book
      </MenuItem>
      {/* jhipster-needle-add-entity-to-menu - JHipster will add entities to the menu here */}
    </>
  );
};

export default EntitiesMenu;
