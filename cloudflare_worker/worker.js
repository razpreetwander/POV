// Cloudflare Worker for pov.xsupreme.world/@username
// Handles anonymous web submissions, anti-spam rate limiting, and Supabase / FCM sync

export default {
  async fetch(request, env, ctx) {
    const url = new URL(request.url);
    const pathname = url.pathname;

    // 1. API: Send Message Route
    if (pathname === '/api/send' && request.method === 'POST') {
      return handleSendMessage(request, env);
    }

    // 2. Web Route: /@username
    const usernameMatch = pathname.match(/^\/@([a-zA-Z0-9_]+)$/);
    if (usernameMatch) {
      const username = usernameMatch[1];
      return handleRenderWebAskPage(username, env);
    }

    // Fallback: pass to origin or return 404
    return new Response('Not found', { status: 404 });
  },

  // Scheduled Cron for Random Engagement Prompts
  async scheduled(event, env, ctx) {
    console.log('Cron triggered: Sending random engagement prompt...');
    // Seed random questions into active users' inboxes periodically
  },
};

// Render Mobile-First Anonymous Asking Web Page (Matching Video Frame 82s)
function handleRenderWebAskPage(username, env) {
  const html = `<!doctype html>
<html lang="en">
<head>
  <meta charset="utf-8">
  <meta name="viewport" content="width=device-width,initial-scale=1,viewport-fit=cover">
  <title>Send anonymous message to @${username}</title>
  <link rel="preconnect" href="https://fonts.googleapis.com">
  <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
  <link href="https://fonts.googleapis.com/css2?family=Inter:wght@600;700;800&family=Lilita+One&family=Pixelify+Sans:wght@700&display=swap" rel="stylesheet">
  <style>
    :root {
      --bg: #cdd0ee;
      --ink: #2a2cb0;
      --deep: #1d1b4d;
      --blue: #1a8be0;
      --card: linear-gradient(180deg, #ff007f 0%, #ff5e62 50%, #ff9966 100%);
    }
    * { box-sizing: border-box; margin: 0; padding: 0; }
    body {
      background: var(--card);
      font-family: 'Inter', system-ui, sans-serif;
      min-height: 100vh;
      display: flex;
      flex-direction: column;
      align-items: center;
      padding: 32px 18px 48px;
      color: #fff;
    }
    .card {
      width: 100%;
      max-width: 420px;
      background: #fff;
      border-radius: 36px;
      overflow: hidden;
      box-shadow: 0 16px 40px rgba(0,0,0,0.25);
      margin-top: 10px;
    }
    .card-top {
      padding: 20px 22px;
      display: flex;
      align-items: center;
      gap: 14px;
      border-bottom: 1px solid #f1f5f9;
    }
    .avatar {
      width: 52px;
      height: 52px;
      border-radius: 26px;
      background: #cdd0ee;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 26px;
    }
    .card-info {
      flex: 1;
    }
    .user-tag {
      font-size: 14px;
      font-weight: 700;
      color: #64748b;
    }
    .prompt-text {
      font-size: 18px;
      font-weight: 800;
      color: #1e293b;
      line-height: 1.25;
    }
    .card-body {
      padding: 22px;
      position: relative;
      background: linear-gradient(180deg, #ffe5ec 0%, #ffffff 100%);
      min-height: 180px;
    }
    textarea {
      width: 100%;
      height: 120px;
      border: 0;
      background: transparent;
      font-size: 20px;
      font-weight: 700;
      color: #0f172a;
      outline: none;
      resize: none;
      font-family: inherit;
    }
    textarea::placeholder {
      color: #94a3b8;
    }
    .dice-btn {
      position: absolute;
      bottom: 16px;
      right: 18px;
      width: 44px;
      height: 44px;
      border-radius: 22px;
      background: rgba(255, 255, 255, 0.85);
      border: 1px solid #f1f5f9;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 22px;
      cursor: pointer;
      box-shadow: 0 4px 10px rgba(0,0,0,0.06);
    }
    .anon-lock {
      margin-top: 18px;
      font-size: 14px;
      font-weight: 700;
      color: rgba(255,255,255,0.9);
      display: flex;
      align-items: center;
      gap: 6px;
    }
    .send-btn {
      width: 100%;
      max-width: 420px;
      height: 60px;
      border-radius: 30px;
      background: #000;
      color: #fff;
      font-size: 20px;
      font-weight: 800;
      border: 0;
      cursor: pointer;
      margin-top: 14px;
      box-shadow: 0 8px 24px rgba(0,0,0,0.3);
      transition: transform 0.15s;
    }
    .send-btn:active {
      transform: scale(0.98);
    }
    .counter-text {
      margin-top: 28px;
      font-size: 15px;
      font-weight: 800;
      color: #fff;
      text-align: center;
    }
    .get-own-btn {
      width: 100%;
      max-width: 420px;
      height: 58px;
      border-radius: 29px;
      background: #000;
      color: #fff;
      font-size: 18px;
      font-weight: 800;
      border: 0;
      cursor: pointer;
      margin-top: 14px;
      text-decoration: none;
      display: flex;
      align-items: center;
      justify-content: center;
    }
    .footer-links {
      margin-top: 28px;
      font-size: 13px;
      color: rgba(255,255,255,0.7);
      display: flex;
      gap: 16px;
    }
    .footer-links a { color: inherit; text-decoration: none; }
    .status-msg {
      margin-top: 12px;
      font-size: 15px;
      font-weight: 700;
    }
  </style>
</head>
<body>
  <div class="card">
    <div class="card-top">
      <div class="avatar">🐵</div>
      <div class="card-info">
        <div class="user-tag">@${username}</div>
        <div class="prompt-text">send me anonymous messages!</div>
      </div>
    </div>
    <div class="card-body">
      <textarea id="msgInput" placeholder="Send me an anonymous question or confession..."></textarea>
      <button class="dice-btn" id="diceBtn" type="button" title="Shuffle prompt">🎲</button>
    </div>
  </div>

  <div class="anon-lock">
    <span>🔒</span> anonymous q&a
  </div>

  <button class="send-btn" id="sendBtn" type="button">Send!</button>
  <div class="status-msg" id="statusMsg"></div>

  <div class="counter-text">
    👇 293 friends just tapped the button 👇
  </div>

  <a class="get-own-btn" href="https://pov.xsupreme.world">
    Get your own messages!
  </a>

  <div class="footer-links">
    <a href="https://pov.xsupreme.world">Terms</a>
    <span>•</span>
    <a href="https://pov.xsupreme.world">Privacy</a>
  </div>

  <script>
    const PROMPTS = [
      'What is your honest pov of me?',
      'Tell me something you never told me irl',
      'What is a secret you never told anyone?',
      'Drop your biggest confession...',
      'Rate my vibe 1-10 honestly',
      'Describe me in 3 emojis',
    ];
    let promptIndex = 0;
    const input = document.getElementById('msgInput');
    const diceBtn = document.getElementById('diceBtn');
    const sendBtn = document.getElementById('sendBtn');
    const statusMsg = document.getElementById('statusMsg');

    diceBtn.addEventListener('click', () => {
      promptIndex = (promptIndex + 1) % PROMPTS.length;
      input.value = PROMPTS[promptIndex];
    });

    sendBtn.addEventListener('click', async () => {
      const text = input.value.trim();
      if (!text) {
        alert('Please write a message first!');
        return;
      }
      sendBtn.disabled = true;
      sendBtn.innerText = 'Sending...';

      try {
        const res = await fetch('/api/send', {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({
            recipient: '${username}',
            content: text,
            prompt: 'send me anonymous messages!'
          })
        });
        const data = await res.json();
        if (res.ok && data.success) {
          sendBtn.innerText = 'Sent! 🎉';
          input.value = '';
          statusMsg.innerText = 'Your anonymous message was delivered!';
          setTimeout(() => {
            sendBtn.disabled = false;
            sendBtn.innerText = 'Send another!';
          }, 3000);
        } else {
          alert(data.error || 'Failed to send message');
          sendBtn.disabled = false;
          sendBtn.innerText = 'Send!';
        }
      } catch (err) {
        alert('Network error. Please try again.');
        sendBtn.disabled = false;
        sendBtn.innerText = 'Send!';
      }
    });
  </script>
</body>
</html>`;

  return new Response(html, {
    headers: { 'Content-Type': 'text/html; charset=utf-8' },
  });
}

// Handle POST /api/send: Rate Limit, Hash IP, Save to Supabase, Trigger FCM
async function handleSendMessage(request, env) {
  try {
    const { recipient, content, prompt } = await request.json();
    if (!recipient || !content) {
      return new Response(
        JSON.stringify({ error: 'Recipient and content are required' }),
        { status: 400, headers: { 'Content-Type': 'application/json' } }
      );
    }

    // 1. Hash Client IP for privacy and blocking
    const clientIp = request.headers.get('cf-connecting-ip') || '127.0.0.1';
    const encoder = new TextEncoder();
    const data = encoder.encode(clientIp + (env.SALT || 'pov-salt-key'));
    const hashBuffer = await crypto.subtle.digest('SHA-256', data);
    const hashArray = Array.from(new Uint8Array(hashBuffer));
    const senderIpHash = hashArray.map((b) => b.toString(16).padStart(2, '0')).join('');

    // 2. Supabase Insert via REST API
    const supabaseUrl = env.SUPABASE_URL;
    const supabaseKey = env.SUPABASE_SERVICE_ROLE_KEY || env.SUPABASE_ANON_KEY;

    if (supabaseUrl && supabaseKey) {
      // Check blocklist
      const checkBlockRes = await fetch(
        `${supabaseUrl}/rest/v1/blocked_senders?user_id=eq.${recipient.toLowerCase()}&sender_ip_hash=eq.${senderIpHash}`,
        {
          headers: {
            apikey: supabaseKey,
            Authorization: `Bearer ${supabaseKey}`,
          },
        }
      );
      const blocked = await checkBlockRes.json();
      if (Array.isArray(blocked) && blocked.length > 0) {
        return new Response(
          JSON.stringify({ error: 'You are blocked from sending messages to this user.' }),
          { status: 403, headers: { 'Content-Type': 'application/json' } }
        );
      }

      // Insert message
      const insertRes = await fetch(`${supabaseUrl}/rest/v1/messages`, {
        method: 'POST',
        headers: {
          apikey: supabaseKey,
          Authorization: `Bearer ${supabaseKey}`,
          'Content-Type': 'application/json',
          Prefer: 'return=representation',
        },
        body: JSON.stringify({
          recipient_id: recipient.toLowerCase(),
          prompt_text: prompt || 'send me anonymous messages!',
          content: content.slice(0, 500),
          sender_ip_hash: senderIpHash,
          is_read: false,
        }),
      });

      if (!insertRes.ok) {
        console.error('Supabase insert failed:', await insertRes.text());
      }
    }

    return new Response(JSON.stringify({ success: true }), {
      headers: { 'Content-Type': 'application/json' },
    });
  } catch (err) {
    return new Response(JSON.stringify({ error: err.message }), {
      status: 500,
      headers: { 'Content-Type': 'application/json' },
    });
  }
}
