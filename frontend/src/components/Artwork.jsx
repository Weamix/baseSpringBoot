import { useState } from 'react';

// TMDB poster references for the demonstration catalogue.
const posters = {
  films: {
    'avatar': 'kyeqWdyUXW608qlYkRqosgbbJyK.jpg',
    'barbie': 'iuFNMS8U5cb6xfzi51Dbkovj7vM.jpg',
    'dune': 'd5NXSklXo0qyIYkgV94XAgMIckC.jpg',
    'dune: part two': '1pdfLvkbY9ohJlCjQH2CZjjYVvJ.jpg',
    'interstellar': 'gEU2QniE6E77NI6lCU6MxlNBvIx.jpg',
    'inception': '9gk7adHYeDvHkCSEqAvQNLV5Uge.jpg',
    'the matrix': 'f89U3ADr1oiB1s9GkdPOEpXUk5H.jpg',
    'oppenheimer': 'ptpr0kGAckfQkJeJIt8st5dglvd.jpg',
    'titanic': '9xjZS2rlVxm8SFx8kPC3aIGCOYQ.jpg',
    'joker': 'udDclJoHjfjb8Ekgsd4FDteOkCU.jpg',
    'fight club': 'pB8BM7pdSp6B6Ih7QZ4DrQ3PmJK.jpg',
    'the godfather': '3bhkrj58Vtu7enYsRolD1fZdja1.jpg',
    'the martian': '5aGhaIHYuQbqlHWvWYqMCnj40y2.jpg',
    'the hangover': 'uluhlXubGu1VxU63X9VHCLWDAYP.jpg',
    'intouchables': '1QU7HKgsQbGpzsJbJK4pAVQV9F5.jpg',
  },
  series: {
    'breaking bad': 'ggFHVNu6YYI5L9pCfOacjizRGt.jpg',
    'peaky blinders': 'vUUqzWa2LnHIVqkaKVlVGkVcZIW.jpg',
    'stranger things': 'uOOtwVbSr4QDjAGIifLDwpb2Pdl.jpg',
    'dark': 'apbrbWs8M9lyOpJYU5WXrpFbk1Z.jpg',
    'black mirror': '7PRddO7z7mcPi21nZTCMGShAyy1.jpg',
    'the last of us': 'uKvVjHNqB5VmOrdxqAt2F7J78ED.jpg',
    'prison break': '5E1BhkCgjLBlqx557Z5yzcN0i88.jpg',
    'better call saul': 'fC2HDm5t0kHl7mTm7jxMR31b7by.jpg',
    'the walking dead': 'n7PVu0hSz2sAsVekpOIoCnkWlbn.jpg',
    'friends': 'f496cm9enuEsZkSPzCwnTESEK5s.jpg',
    'the office': '7DJKHzAi83BmQrWLrYYOqcoKfhR.jpg',
    'loki': 'voHUmluYmKyleFkTu3lOXQG702u.jpg',
  },
};

function PosterImage({ url }) {
  const [failed, setFailed] = useState(false);
  return failed ? null : <img className="real-poster" src={url} alt="" loading="lazy" onError={() => setFailed(true)} />;
}

export default function Artwork({ seed = 0, wide = false, title = '', kind = '' }) {
  const n = Math.abs(Number(seed) || 0) % 4;
  const path = posters[kind]?.[String(title).trim().toLowerCase()];
  const url = path ? `https://image.tmdb.org/t/p/w500/${path}` : null;
  return <div aria-hidden="true" className={`art art-${n} ${wide ? 'art-wide' : ''}`}>
    <i className="planet"/><i className="ring"/><i className="horizon"/><i className="grain"/>
    {url && <PosterImage key={url} url={url}/>}
  </div>;
}
