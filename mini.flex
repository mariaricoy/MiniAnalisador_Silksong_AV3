import java_cup.runtime.Symbol;
%%
%public
%class Lexer
%unicode
%cup
%line
%column
%type Symbol
%eofval{
 return new Symbol(sym.EOF, yyline+1, yycolumn+1);
%eofval}
%{
 private Symbol t(int kind) { return new Symbol(kind, yyline+1, yycolumn+1); }
 private Symbol t(int kind,Object value) { return new Symbol(kind, yyline+1, yycolumn+1, value); }
%}
ESPACO = [ \t\r\n]+
ID = [a-zA-Z_][a-zA-Z_0-9]*
NUM = [0-9]+
%%
{ESPACO}          { }
"//"[^\r\n]*      { }
"numero"          { return t(sym.INT); }
"logico"          { return t(sym.BOOL); }
"verdadeiro"      { return t(sym.TRUE); }
"falso"           { return t(sym.FALSE); }
"mostrar"         { return t(sym.PRINT); }
"se"              { return t(sym.IF); }
"seda"            { return t(sym.SEDA); }
"tecer"           { return t(sym.TECER); }
"desfazer"        { return t(sym.DESFAZER); }
"=="              { return t(sym.EQ); }
">"               { return t(sym.GT); }
"<"               { return t(sym.LT); }
"="               { return t(sym.ASSIGN); }
"+"               { return t(sym.PLUS); }
"-"               { return t(sym.MINUS); }
"*"               { return t(sym.STAR); }
"/"               { return t(sym.SLASH); }
";"               { return t(sym.SEMI); }
"("               { return t(sym.LP); }
")"               { return t(sym.RP); }
"{"               { return t(sym.LB); }
"}"               { return t(sym.RB); }
{NUM}             { return t(sym.NUM, yytext()); }
{ID}              { return t(sym.ID, yytext()); }
.                 { throw new LexicalException("Erro lexico na linha " + (yyline+1) + ", coluna " + (yycolumn+1) + ": caractere invalido '" + yytext() + "'"); }
