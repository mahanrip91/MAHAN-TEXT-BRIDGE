const { app, BrowserWindow, shell, session, Menu } = require('electron');
const path = require('node:path');
const APP_URL = 'https://mahanrip91.github.io/MAHAN-TEXT-BRIDGE/';
let win;
function createWindow() {
  win = new BrowserWindow({width:1180,height:820,minWidth:760,minHeight:600,title:'MAHAN TEXT BRIDGE',backgroundColor:'#0a1020',autoHideMenuBar:true,show:false,webPreferences:{preload:path.join(__dirname,'preload.cjs'),contextIsolation:true,nodeIntegration:false,sandbox:true,webSecurity:true}});
  win.once('ready-to-show',()=>win.show());
  win.webContents.setWindowOpenHandler(({url})=>{if(url.startsWith('https://'))shell.openExternal(url);return {action:'deny'};});
  win.webContents.on('will-navigate',(event,url)=>{if(!url.startsWith(APP_URL)){event.preventDefault();if(url.startsWith('https://'))shell.openExternal(url);}});
  win.loadURL(APP_URL); win.on('closed',()=>{win=null;});
}
app.whenReady().then(()=>{session.defaultSession.setPermissionRequestHandler((_wc,permission,callback)=>callback(permission==='media'));Menu.setApplicationMenu(null);createWindow();app.on('activate',()=>{if(BrowserWindow.getAllWindows().length===0)createWindow();});});
app.on('window-all-closed',()=>{if(process.platform!=='darwin')app.quit();});
