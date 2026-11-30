package com.example.mailsender;

import android.app.Activity; import android.os.Bundle; import android.view.View; import android.widget.*; import java.util.*; import javax.mail.*; import javax.mail.internet.*;

public class MainActivity extends Activity {
 EditText host,port,user,pass,from,to,subject,body; Spinner mode; CheckBox html; Button send; TextView status;
 EditText field(String hint, boolean password){ EditText e=new EditText(this); e.setHint(hint); if(password)e.setInputType(129); return e; }
 @Override public void onCreate(Bundle b){super.onCreate(b); ScrollView sc=new ScrollView(this); LinearLayout l=new LinearLayout(this); l.setOrientation(1); l.setPadding(24,18,24,18); sc.addView(l); setContentView(sc);
 host=field("SMTP Host",false); port=field("SMTP Port",false); port.setInputType(2); user=field("SMTP username",false); pass=field("SMTP password",true); from=field("From email",false); to=field("Recipient (one address)",false); subject=field("Subject",false); body=field("Message text or HTML",false); body.setMinLines(5); body.setGravity(48);
 add(l,"SMTP settings"); add(l,host);add(l,port);add(l,user);add(l,pass);add(l,from);add(l,to);add(l,subject);add(l,body);
 html=new CheckBox(this); html.setText("Message is HTML"); add(l,html);
 mode=new Spinner(this); String[] modes={"Auto","None","SSL","STARTTLS (required)","STARTTLS (optional)"}; mode.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,modes)); add(l,mode);
 send=new Button(this);send.setText("Send one email");add(l,send);status=new TextView(this);status.setPadding(0,12,0,12);add(l,status);
 send.setOnClickListener(v->sendOne()); }
 void add(LinearLayout l,View v){l.addView(v);} void add(LinearLayout l,String s){TextView t=new TextView(this);t.setText(s);t.setTextSize(20);t.setPadding(0,12,0,8);l.addView(t);}
 void sendOne(){ final String h=host.getText().toString().trim(), p=port.getText().toString().trim(), u=user.getText().toString(), pw=pass.getText().toString(), f=from.getText().toString().trim(), r=to.getText().toString().trim(), sj=subject.getText().toString(), msg=body.getText().toString(); if(h.isEmpty()||p.isEmpty()||f.isEmpty()||r.isEmpty()){status.setText("Host, port, From, and recipient are required.");return;} send.setEnabled(false);status.setText("Sending…");
 new Thread(()->{String result; try{int pn=Integer.parseInt(p);String selected=mode.getSelectedItem().toString();Properties props=new Properties();props.put("mail.smtp.host",h);props.put("mail.smtp.port",p);props.put("mail.smtp.auth",(!u.isEmpty()).toString());props.put("mail.smtp.connectiontimeout","15000");props.put("mail.smtp.timeout","15000");props.put("mail.smtp.writetimeout","15000");
 boolean ssl=selected.equals("SSL")||(selected.equals("Auto")&&pn==465); boolean tls=selected.startsWith("STARTTLS")||(selected.equals("Auto")&&(pn==587||pn==25)); if(ssl)props.put("mail.smtp.ssl.enable","true"); if(tls){props.put("mail.smtp.starttls.enable","true");props.put("mail.smtp.starttls.required",selected.equals("STARTTLS (required)")||selected.equals("Auto"));} if(selected.equals("None")){props.put("mail.smtp.starttls.enable","false");props.put("mail.smtp.ssl.enable","false");}
 Session session=Session.getInstance(props,u.isEmpty()?null:new Authenticator(){protected PasswordAuthentication getPasswordAuthentication(){return new PasswordAuthentication(u,pw);}}); MimeMessage mm=new MimeMessage(session);mm.setFrom(new InternetAddress(f));mm.setRecipient(Message.RecipientType.TO,new InternetAddress(r));mm.setSubject(sj,"UTF-8"); if(html.isChecked())mm.setContent(msg,"text/html; charset=UTF-8");else mm.setText(msg,"UTF-8");Transport.send(mm);result="Message sent.";
 }catch(Exception e){result="Send failed: "+e.getClass().getSimpleName()+" — "+e.getMessage();} final String out=result;runOnUiThread(()->{status.setText(out);send.setEnabled(true);});}).start(); }
}
