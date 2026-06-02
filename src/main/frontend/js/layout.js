// assets/js/layout.js

// 1. LE COMPOSANT HEADER
class CustomHeader extends HTMLElement {
  connectedCallback() {
    this.innerHTML = `
            <header class="w-full h-20 bg-zen-light-card dark:bg-zen-dark-card border-b border-[#e6e1d6] dark:border-[#544c44] flex items-center justify-between px-12 shadow-sm transition-colors duration-300">
                <div class="flex-1 text-center">
                    <span class="text-2xl uppercase tracking-[0.4em] font-title font-bold text-zen-light-text dark:text-white">Okinaflow</span>
                </div>
                <a href="./user-info.html" class="bg-zen-light-btn hover:bg-[#8c7e6d] dark:bg-zen-dark-btn dark:hover:bg-[#7d7267] text-[#faf8f5] text-xs font-bold py-2 px-6 rounded-lg transition-all shadow-md active:scale-95">
                    User Infos
                </a>
            </header>
        `;
  }
}

// 2. LE COMPOSANT FOOTER
class CustomFooter extends HTMLElement {
  connectedCallback() {
    this.innerHTML = `
            <footer class="w-full bg-zen-light-card dark:bg-zen-dark-card border-t border-[#e6e1d6] dark:border-[#544c44] py-6 text-center text-xs text-[#8c7e6d] dark:text-[#a39485] transition-colors duration-300 mt-auto">
                <p class="font-sans">© 2026 <span class="font-title font-bold tracking-widest uppercase">Okinaflow</span> - Tous droits réservés.</p>
            </footer>
        `;
  }
}


// Enregistrement des balises personnalisées auprès du navigateur
customElements.define("custom-header", CustomHeader);
customElements.define("custom-footer", CustomFooter);
