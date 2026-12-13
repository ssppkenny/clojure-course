// Parinfer on every editor, with one switch (#parinfer) that the browser remembers.
// With Parinfer the indentation decides where closing brackets go, so CodeMirror only closes quotes.
window.courseParinfer = (() => {
  const editors = [];
  const box = document.getElementById('parinfer');
  let on = localStorage.getItem('parinfer') !== 'off';

  function apply(cm) {
    cm.setOption('autoCloseBrackets', on ? '""' : '()[]{}""');
    if (on) {
      if (cm.__parinfer__) parinferCodeMirror.enable(cm);
      else parinferCodeMirror.init(cm);
    } else if (cm.__parinfer__) {
      parinferCodeMirror.disable(cm);
    }
  }

  if (box) {
    box.checked = on;
    box.onchange = () => {
      on = box.checked;
      localStorage.setItem('parinfer', on ? 'on' : 'off');
      editors.forEach(apply);
    };
  }

  return { attach(cm) { editors.push(cm); apply(cm); } };
})();
