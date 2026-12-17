import book from 'app/entities/book/book.reducer';
import libraryEntry from 'app/entities/library-entry/library-entry.reducer';
import shelf from 'app/entities/shelf/shelf.reducer';
/* jhipster-needle-add-reducer-import - JHipster will add reducer here */

const entitiesReducers = {
  book,
  libraryEntry,
  shelf,
  // jhipster-needle-add-reducer-combine - JHipster will add reducer here
};

export default entitiesReducers;
