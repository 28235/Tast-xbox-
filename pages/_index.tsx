import React, { useEffect, useState } from 'react';
import { Library, ShoppingBag, Search, Settings, Gamepad2, MicOff, BatteryMedium, Headphones, MonitorCog, Cloud, Sparkles, CircleUserRound, ChevronLeft, ChevronRight, Users, LogIn, LogOut, SlidersHorizontal, X, UserRound, Bell, Wifi, Bluetooth, ChevronRight as RowArrow } from 'lucide-react';
import styles from './_index.module.css';

const games = [
  { title: 'Starfield', art: 'https://images.unsplash.com/photo-1446776811953-b23d57bd21aa?auto=format&fit=crop&w=1000&q=85', background: 'https://images.unsplash.com/photo-1462331940025-496dfbfc7564?auto=format&fit=crop&w=2200&q=90', kind: 'space' },
  { title: 'Fortnite', art: 'https://images.unsplash.com/photo-1542751371-adc38448a05e?auto=format&fit=crop&w=600&q=85', background: 'https://images.unsplash.com/photo-1519608487953-e999c86e7455?auto=format&fit=crop&w=2200&q=90' },
  { title: 'Diablo IV', art: 'https://images.unsplash.com/photo-1518709268805-4e9042af9f23?auto=format&fit=crop&w=600&q=85', background: 'https://images.unsplash.com/photo-1511497584788-876760111969?auto=format&fit=crop&w=2200&q=90' },
  { title: 'Assassin’s Creed', art: 'https://images.unsplash.com/photo-1518709594023-6eab9abad7a3?auto=format&fit=crop&w=600&q=85', background: 'https://images.unsplash.com/photo-1470770841072-f978cf4d019e?auto=format&fit=crop&w=2200&q=90' },
  { title: 'Ghostwire', art: 'https://images.unsplash.com/photo-1519608487953-e999c86e7455?auto=format&fit=crop&w=600&q=85', background: 'https://images.unsplash.com/photo-1519608487953-e999c86e7455?auto=format&fit=crop&w=2200&q=90' },
  { title: 'Forza Motorsport', art: 'https://images.unsplash.com/photo-1503376780353-7e6692767b70?auto=format&fit=crop&w=600&q=85', background: 'https://images.unsplash.com/photo-1503376780353-7e6692767b70?auto=format&fit=crop&w=2200&q=90' },
  { title: 'Minecraft', art: 'https://images.unsplash.com/photo-1607513746994-51f730a44832?auto=format&fit=crop&w=600&q=85', background: 'https://images.unsplash.com/photo-1470770841072-f978cf4d019e?auto=format&fit=crop&w=2200&q=90' },
  { title: 'Disney+', art: 'https://images.unsplash.com/photo-1489599849927-2ee91cede3ba?auto=format&fit=crop&w=600&q=85', background: 'https://images.unsplash.com/photo-1489599849927-2ee91cede3ba?auto=format&fit=crop&w=2200&q=90' },
  { title: 'Party Animals', art: 'https://images.unsplash.com/photo-1535223289827-42f1e9919769?auto=format&fit=crop&w=600&q=85', background: 'https://images.unsplash.com/photo-1535223289827-42f1e9919769?auto=format&fit=crop&w=2200&q=90' },
];

const cards = [
  { title: 'Browse your games', subtitle: '', image: 'https://images.unsplash.com/photo-1542751371-adc38448a05e?auto=format&fit=crop&w=900&q=85', icon: Gamepad2 },
  { title: 'Customize your Home', subtitle: '', image: 'https://images.unsplash.com/photo-1519608487953-e999c86e7455?auto=format&fit=crop&w=900&q=85', icon: MonitorCog },
  { title: 'Forza Horizon 5', subtitle: 'GAME PASS', image: 'https://images.unsplash.com/photo-1503376780353-7e6692767b70?auto=format&fit=crop&w=900&q=85', icon: null },
  { title: 'Play like a Pro', subtitle: '', image: 'https://images.unsplash.com/photo-1593305841991-05c297ba4575?auto=format&fit=crop&w=900&q=85', icon: Gamepad2 },
];

export default function Home() {
  const [selected, setSelected] = useState(0);
  const [focusedRow, setFocusedRow] = useState<'games' | 'cards'>('games');
  const [selectedCard, setSelectedCard] = useState(0);
  const [time, setTime] = useState('04:55 pm');
  const [guideOpen, setGuideOpen] = useState(false);
  const [guideTab, setGuideTab] = useState<'xbox' | 'friends'>('xbox');
  const [guideSelection, setGuideSelection] = useState(0);

  useEffect(() => {
    const update = () => setTime(new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit', hour12: true }).toLowerCase());
    update();
    const timer = window.setInterval(update, 30000);
    return () => window.clearInterval(timer);
  }, []);

  useEffect(() => {
    const onKey = (e: KeyboardEvent) => {
      if (guideOpen) {
        if (e.key === 'Escape' || e.key === 'Backspace') { e.preventDefault(); setGuideOpen(false); return; }
        if (e.key === 'ArrowLeft' || e.key === 'ArrowRight') { e.preventDefault(); setGuideTab(v => v === 'xbox' ? 'friends' : 'xbox'); return; }
        if (e.key === 'ArrowDown') { e.preventDefault(); setGuideSelection(v => Math.min(v + 1, 3)); return; }
        if (e.key === 'ArrowUp') { e.preventDefault(); setGuideSelection(v => Math.max(v - 1, 0)); return; }
        if (e.key === 'Enter' || e.key === ' ') { e.preventDefault(); return; }
        return;
      }
      if (['ArrowLeft', 'ArrowRight', 'ArrowUp', 'ArrowDown', 'Enter', ' '].includes(e.key)) e.preventDefault();
      if (e.key === 'Escape' || e.key === 'Backspace') setGuideOpen(false);
      if (e.key === 'ArrowLeft') focusedRow === 'games' ? setSelected(v => (v + games.length - 1) % games.length) : setSelectedCard(v => (v + cards.length - 1) % cards.length);
      if (e.key === 'ArrowRight') focusedRow === 'games' ? setSelected(v => (v + 1) % games.length) : setSelectedCard(v => (v + 1) % cards.length);
      if (e.key === 'ArrowDown') setFocusedRow('cards');
      if (e.key === 'ArrowUp') setFocusedRow('games');
    };
    window.addEventListener('keydown', onKey);
    return () => window.removeEventListener('keydown', onKey);
  }, [focusedRow]);

  const current = games[selected];
  return (
    <main className={styles.screen} style={{ backgroundImage: `linear-gradient(180deg, rgba(3,6,12,.72) 0%, rgba(3,6,12,.12) 33%, rgba(3,6,12,.05) 54%, rgba(3,6,12,.7) 100%), url("${current.background}")` }}>
      <div className={styles.backdropShade} />
      <header className={styles.topbar}>
        <div className={styles.profile}>
          <div className={styles.avatar}><CircleUserRound size={25} strokeWidth={1.8} /></div>
          <div className={styles.profileText}><div className={styles.gamertag}>NewSasquatch <span>ULTIMATE</span></div><div className={styles.gamerscore}><b>G</b> 21,337</div></div>
        </div>
        <nav className={styles.navIcons} aria-label="Dashboard icons">
          <button className={styles.navIcon} aria-label="Library"><Library /></button>
          <button className={styles.navIcon} aria-label="Store"><ShoppingBag /></button>
          <button className={`${styles.navIcon} ${styles.passIcon}`} aria-label="Game Pass"><span>GAME<br/>PASS</span></button>
          <button className={styles.navIcon} aria-label="Search"><Search /></button>
          <button className={`${styles.navIcon} ${styles.gear}`} aria-label="Xbox guide and settings" onClick={() => { setGuideOpen(true); setGuideTab('xbox'); setGuideSelection(0); }}><Settings /><i /></button>
        </nav>
        <div className={styles.status}><MicOff /><BatteryMedium /><span>{time}</span></div>
      </header>

      <section className={styles.gamesRail} aria-label="Games">
        {games.map((game, gameIndex) => {
          return <button key={game.title} className={`${styles.gameTile} ${selected === gameIndex && focusedRow === 'games' ? styles.focused : ''}`} onClick={() => { setSelected(gameIndex); setFocusedRow('games'); }} onMouseEnter={() => { setSelected(gameIndex); setFocusedRow('games'); }}>
            <img src={game.art} alt="" />
            <div className={styles.gameTitle}>{game.title}</div>
          </button>;
        })}
      </section>

      <section className={styles.promoRail} aria-label="Featured cards">
        {cards.map((card, index) => {
          const Icon = card.icon;
          return <button key={card.title} className={`${styles.promoCard} ${focusedRow === 'cards' && selectedCard === index ? styles.cardFocused : ''}`} style={{ backgroundImage: `linear-gradient(0deg, rgba(0,0,0,.82), rgba(0,0,0,.04) 72%), url("${card.image}")` }} onMouseEnter={() => { setSelectedCard(index); setFocusedRow('cards'); }} onClick={() => { setSelectedCard(index); setFocusedRow('cards'); }}>
            {card.subtitle && <span className={styles.cardTag}><span className={styles.xMark}>X</span> {card.subtitle}</span>}
            {Icon && <Icon className={styles.cardIcon} strokeWidth={1.55} />}
            <span className={styles.cardTitle}>{card.title}</span>
          </button>;
        })}
      </section>
      <div className={styles.railHint}><ChevronLeft size={15}/><span>Use your controller to explore</span><ChevronRight size={15}/></div>

      {guideOpen && <div className={styles.guideScrim} onClick={() => setGuideOpen(false)}>
        <section className={styles.guidePanel} role="dialog" aria-modal="true" aria-label="Xbox guide" onClick={e => e.stopPropagation()}>
          <button className={styles.guideClose} aria-label="Close" onClick={() => setGuideOpen(false)}><X size={18}/></button>
          <div className={styles.guideAccount}>
            <div className={styles.guideAvatar}><CircleUserRound size={30}/></div>
            <div className={styles.guideAccountCopy}><strong>NewSasquatch</strong><span>Account &amp; profile</span><small><b>G</b> 21,337&nbsp; · &nbsp;ULTIMATE</small></div>
            <span className={styles.onlineDot}/>
          </div>
          <div className={styles.guideTabs} role="tablist" aria-label="Xbox guide sections">
            <button role="tab" aria-selected={guideTab === 'xbox'} className={guideTab === 'xbox' ? styles.guideTabActive : ''} onClick={() => setGuideTab('xbox')}><Gamepad2 size={17}/> Xbox</button>
            <button role="tab" aria-selected={guideTab === 'friends'} className={guideTab === 'friends' ? styles.guideTabActive : ''} onClick={() => setGuideTab('friends')}><Users size={17}/> Friends <span className={styles.friendCount}>0</span></button>
          </div>
          {guideTab === 'xbox' ? <div className={styles.guideRows}>
            <button className={`${styles.guideRow} ${guideSelection === 0 ? styles.guideRowSelected : ''}`} onMouseEnter={() => setGuideSelection(0)}><span className={styles.rowIcon}><LogIn size={19}/></span><span className={styles.rowCopy}><strong>Sign in with Microsoft</strong><small>Connect your Microsoft account</small></span><RowArrow size={16}/></button>
            <button className={`${styles.guideRow} ${guideSelection === 1 ? styles.guideRowSelected : ''}`} onMouseEnter={() => setGuideSelection(1)}><span className={styles.rowIcon}><LogOut size={19}/></span><span className={styles.rowCopy}><strong>Sign out</strong><small>Sign out of this profile</small></span><RowArrow size={16}/></button>
            <div className={styles.guideDivider}/>
            <button className={`${styles.guideRow} ${guideSelection === 2 ? styles.guideRowSelected : ''}`} onMouseEnter={() => setGuideSelection(2)}><span className={styles.rowIcon}><Gamepad2 size={19}/></span><span className={styles.rowCopy}><strong>Controller</strong><small>Controller and accessories</small></span><RowArrow size={16}/></button>
            <button className={`${styles.guideRow} ${guideSelection === 3 ? styles.guideRowSelected : ''}`} onMouseEnter={() => setGuideSelection(3)}><span className={styles.rowIcon}><Settings size={19}/></span><span className={styles.rowCopy}><strong>Settings</strong><small>Console preferences</small></span><RowArrow size={16}/></button>
          </div> : <div className={styles.friendsEmpty}><div className={styles.friendsGlyph}><Users size={27}/></div><strong>Your friends are here</strong><span>Sign in to see friends and what they’re playing.</span><button onClick={() => setGuideTab('xbox')}>Sign in with Microsoft</button></div>}
          <div className={styles.guideFooter}><span><span className={styles.xButton}>A</span> Select</span><span><span className={styles.xButton}>B</span> Back</span><span className={styles.guideFooterBrand}><span className={styles.miniXbox}>X</span> XBOX</span></div>
        </section>
      </div>}
    </main>
  );
}
