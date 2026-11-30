import { Pipe, PipeTransform } from '@angular/core';
import * as marked from 'marked';
import hljs from 'highlight.js/lib/core';
import plaintext from 'highlight.js/lib/languages/plaintext';
import java from 'highlight.js/lib/languages/java';
import javascript from 'highlight.js/lib/languages/javascript';
import typescript from 'highlight.js/lib/languages/typescript';
import python from 'highlight.js/lib/languages/python';
import sql from 'highlight.js/lib/languages/sql';
import xml from 'highlight.js/lib/languages/xml';
import css from 'highlight.js/lib/languages/css';
import json from 'highlight.js/lib/languages/json';
import bash from 'highlight.js/lib/languages/bash';
import c from 'highlight.js/lib/languages/c';
import cpp from 'highlight.js/lib/languages/cpp';

let languagesRegistered = false;

function registerCoreLanguages(): void {
  if (languagesRegistered) return;
  hljs.registerLanguage('plaintext', plaintext);
  hljs.registerLanguage('java', java);
  hljs.registerLanguage('javascript', javascript);
  hljs.registerLanguage('js', javascript);
  hljs.registerLanguage('typescript', typescript);
  hljs.registerLanguage('ts', typescript);
  hljs.registerLanguage('python', python);
  hljs.registerLanguage('py', python);
  hljs.registerLanguage('sql', sql);
  hljs.registerLanguage('html', xml);
  hljs.registerLanguage('xml', xml);
  hljs.registerLanguage('css', css);
  hljs.registerLanguage('json', json);
  hljs.registerLanguage('bash', bash);
  hljs.registerLanguage('sh', bash);
  hljs.registerLanguage('c', c);
  hljs.registerLanguage('cpp', cpp);
  languagesRegistered = true;
}

@Pipe({
  name: 'markdown',
  standalone: true,
})
export class MarkdownPipe implements PipeTransform {
  private readonly markedInstance: marked.Marked;

  constructor() {
    registerCoreLanguages();
    const renderer = new marked.Renderer();
    renderer.code = (token: { text: string; lang?: string; escaped?: boolean }) => {
      const language = (token.lang || 'plaintext').toLowerCase();
      const validLang = hljs.getLanguage(language) ? language : 'plaintext';
      const highlighted = hljs.highlight(token.text, { language: validLang, ignoreIllegals: true }).value;
      return `<pre><code class="hljs ${validLang}">${highlighted}</code></pre>`;
    };

    this.markedInstance = new marked.Marked({ renderer, async: false });
  }

  transform(value: string): string {
    if (!value) {
      return '';
    }
    return this.markedInstance.parse(value) as string;
  }
}
