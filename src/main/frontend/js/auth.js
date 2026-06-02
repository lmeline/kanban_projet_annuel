// --- FORMULAIRES ---

const loginForm = `
    <div>
        <label
            for="email"
            class="block text-xs font-bold text-[#706253] dark:text-[#a39485] uppercase tracking-wider mb-1"
            >Email</label
        >
        <input
            type="email"
            id="email"
            name="email"
            required
            placeholder="name@okina.com"
            class="w-full px-4 py-2.5 bg-[#fbfaf7] dark:bg-zen-dark-input border border-[#dcd6cd] dark:border-[#59524a] rounded-lg text-zen-light-text dark:text-zen-dark-text placeholder-[#c4b9ac] dark:placeholder-[#6e6357] text-sm focus:outline-none focus:border-zen-light-btn dark:focus:border-zen-dark-btn focus:ring-1 focus:ring-zen-light-btn transition"
        />
    </div>

    <div>
        <label
            for="password"
            class="block text-xs font-bold text-[#706253] dark:text-[#a39485] uppercase tracking-wider mb-1"
            >Password</label
        >
        <input
            type="password"
            id="password"
            name="password"
            required
            placeholder="••••••••"
            class="w-full px-4 py-2.5 bg-[#fbfaf7] dark:bg-zen-dark-input border border-[#dcd6cd] dark:border-[#59524a] rounded-lg text-zen-light-text dark:text-zen-dark-text placeholder-[#c4b9ac] dark:placeholder-[#6e6357] text-sm focus:outline-none focus:border-zen-light-btn dark:focus:border-zen-dark-btn focus:ring-1 focus:ring-zen-light-btn transition"
        />
    </div>
    <div class="flex items-center justify-between text-xs font-medium text-[#8c7e6d] dark:text-[#a39485]">
            <label
            class="flex items-center space-x-2 cursor-pointer select-none"
            >
            <input
                type="checkbox"
                name="remember-me"
                class="w-3.5 h-3.5 accent-zen-light-btn dark:accent-zen-dark-btn rounded border-[#dcd6cd]"
            />
            <span>Remember me</span>
            </label>
            <a
            href="#"
            class="hover:text-zen-light-text dark:hover:text-white hover:underline transition"
            >Forgot Password?</a
            >
    </div>

    <button type="submit" class="w-full mt-2 bg-zen-light-btn hover:bg-[#8c7e6d] dark:bg-zen-dark-btn dark:hover:bg-[#7d7267] text-white font-semibold py-3 px-4 rounded-xl shadow-md transition-all duration-200 text-sm active:scale-[0.99] transform">
        Login
    </button>
`;

const signupForm = `
     <div>
         <label
            for="Pseudo"
            class="block text-xs font-bold text-[#706253] dark:text-[#a39485] uppercase tracking-wider mb-1"
            >Pseudo</label
        >
        <input
            type="Pseudo"
            id="Pseudo"
            name="Pseudo"
            required
            placeholder="Jean"
            class="w-full px-4 py-2.5 bg-[#fbfaf7] dark:bg-zen-dark-input border border-[#dcd6cd] dark:border-[#59524a] rounded-lg text-zen-light-text dark:text-zen-dark-text placeholder-[#c4b9ac] dark:placeholder-[#6e6357] text-sm focus:outline-none focus:border-zen-light-btn dark:focus:border-zen-dark-btn focus:ring-1 focus:ring-zen-light-btn transition mb-2"
        />
        <label
            for="email"
            class="block text-xs font-bold text-[#706253] dark:text-[#a39485] uppercase tracking-wider mb-1"
            >Email</label
        >
        <input
            type="email"
            id="email"
            name="email"
            required
            placeholder="name@okina.com"
            class="w-full px-4 py-2.5 bg-[#fbfaf7] dark:bg-zen-dark-input border border-[#dcd6cd] dark:border-[#59524a] rounded-lg text-zen-light-text dark:text-zen-dark-text placeholder-[#c4b9ac] dark:placeholder-[#6e6357] text-sm focus:outline-none focus:border-zen-light-btn dark:focus:border-zen-dark-btn focus:ring-1 focus:ring-zen-light-btn transition"
        />
    </div>

    <div>
        <label
            for="password"
            class="block text-xs font-bold text-[#706253] dark:text-[#a39485] uppercase tracking-wider mb-1"
            >Password</label
        >
        <input
            type="password"
            id="password"
            name="password"
            required
            placeholder="••••••••"
            class="w-full px-4 py-2.5 bg-[#fbfaf7] dark:bg-zen-dark-input border border-[#dcd6cd] dark:border-[#59524a] rounded-lg text-zen-light-text dark:text-zen-dark-text placeholder-[#c4b9ac] dark:placeholder-[#6e6357] text-sm focus:outline-none focus:border-zen-light-btn dark:focus:border-zen-dark-btn focus:ring-1 focus:ring-zen-light-btn transition mb-2"
        />
         <label
            for="password"
            class="block text-xs font-bold text-[#706253] dark:text-[#a39485] uppercase tracking-wider mb-1"
            >Password</label
        >
        <input
            type="password"
            id="password"
            name="password"
            required
            placeholder="••••••••"
            class="w-full px-4 py-2.5 bg-[#fbfaf7] dark:bg-zen-dark-input border border-[#dcd6cd] dark:border-[#59524a] rounded-lg text-zen-light-text dark:text-zen-dark-text placeholder-[#c4b9ac] dark:placeholder-[#6e6357] text-sm focus:outline-none focus:border-zen-light-btn dark:focus:border-zen-dark-btn focus:ring-1 focus:ring-zen-light-btn transition"
        />
    </div>
    <div class="flex items-center justify-between text-xs font-medium text-[#8c7e6d] dark:text-[#a39485]">
            <label
            class="flex items-center space-x-2 cursor-pointer select-none"
            >
            <input
                type="checkbox"
                name="remember-me"
                class="w-3.5 h-3.5 accent-zen-light-btn dark:accent-zen-dark-btn rounded border-[#dcd6cd]"
            />
            <span>Remember me</span>
            </label>
            <a
            href="#"
            class="hover:text-zen-light-text dark:hover:text-white hover:underline transition"
            >Forgot Password?</a
            >
    </div>

    <button type="submit" class="w-full mt-2 bg-zen-light-btn hover:bg-[#8c7e6d] dark:bg-zen-dark-btn dark:hover:bg-[#7d7267] text-white font-semibold py-3 px-4 rounded-xl shadow-md transition-all duration-200 text-sm active:scale-[0.99] transform">
        S'inscrire
    </button>
`;

document.addEventListener("DOMContentLoaded", () => {
  const loginBtn = document.getElementById("loginBtn");
  const signupBtn = document.getElementById("signupBtn");

  const lightImg = document.getElementById("lightImg");
  const darkImg = document.getElementById("darkImg");

  const formTitle = document.getElementById("formTitle");
  const formContent = document.getElementById("formContent");

  if (
    !loginBtn ||
    !signupBtn ||
    !formTitle ||
    !formContent
  ) {
    return;
  }

  function showLogin() {
    formTitle.textContent = "Login to your Account";
    formContent.innerHTML = loginForm;

    loginBtn.classList.remove("bg-[#8c7e6d]");
    loginBtn.classList.add("bg-zen-light-btn");

    signupBtn.classList.remove("bg-zen-light-btn");
    signupBtn.classList.add("bg-[#8c7e6d]");

    if (lightImg) {
      lightImg.src = "/static/img/image-login-light.png";
    }

    if (darkImg) {
      darkImg.src = "/static/img/image-login-dark.png";
    }
  }

  function showSignup() {
    formTitle.textContent = "Create your Account";
    formContent.innerHTML = signupForm;

    signupBtn.classList.remove("bg-[#8c7e6d]");
    signupBtn.classList.add("bg-zen-light-btn");

    loginBtn.classList.remove("bg-zen-light-btn");
    loginBtn.classList.add("bg-[#8c7e6d]");

    if (lightImg) {
      lightImg.src = "/static/img/image-login-light.png";
    }

    if (darkImg) {
      darkImg.src = "/static/img/image-login-dark.png";
    }
  }

  loginBtn.addEventListener("click", showLogin);
  signupBtn.addEventListener("click", showSignup);

  showLogin();
});
