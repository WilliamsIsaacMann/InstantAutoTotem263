// Walking bot used by the 1.12.2 Forge behavior cell. The server-side probe
// observes real movement from this bot and verifies the mod keeps it sprinting.
const mineflayer = require('mineflayer');

const bot = mineflayer.createBot({
  host: '127.0.0.1',
  port: 25565,
  username: 'ASProbeBot',
  version: '1.12.2',
});

const timeout = setTimeout(() => {
  console.log('AS_BOT_TIMEOUT');
  bot.quit();
  process.exit(0);
}, 180000);

bot.on('spawn', () => {
  console.log('AS_BOT_SPAWNED');
  bot.setControlState('forward', true);
  const jump = setInterval(() => {
    bot.setControlState('jump', true);
    setTimeout(() => bot.setControlState('jump', false), 300);
  }, 1000);
  bot.once('end', () => clearInterval(jump));
});
bot.on('error', (err) => {
  console.error('AS_BOT_ERROR', err && err.message ? err.message : err);
  clearTimeout(timeout);
  process.exit(1);
});
bot.on('end', () => {
  clearTimeout(timeout);
  process.exit(0);
});
