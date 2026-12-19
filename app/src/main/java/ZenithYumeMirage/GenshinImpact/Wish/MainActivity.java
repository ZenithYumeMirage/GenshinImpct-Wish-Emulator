package ZenithYumeMirage.GenshinImpact.Wish;

import android.app.*;
import android.os.Bundle;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Color;
import android.content.res.ColorStateList;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.util.*;

public class MainActivity extends Activity {
    int ink=0xff354b68, gold=0xff785500, bg=0xfff9f9ff, white=0xffffffff, muted=0xff455569, surface=0xffe8edf7, primaryContainer=0xffd5e3ff;
    final String[] titles={"角色限定","常驻祈愿","武器限定","仓库"};
    final String[] labels={"五星 UP","五星非 UP","四星 UP","四星非 UP","三星武器"};
    final String[][] defaults={
        {"雷电将军","琴,迪卢克,七七,莫娜,刻晴,提纳里,迪希雅","香菱,九条裟罗,砂糖","行秋,菲谢尔,班尼特,诺艾尔","黎明神剑,弹弓,讨龙英杰谭"},
        {"","琴,迪卢克,七七,莫娜,刻晴,天空之刃,阿莫斯之弓","配置未使用","香菱,行秋,菲谢尔,班尼特,西风剑,祭礼弓","黎明神剑,弹弓,讨龙英杰谭"},
        {"薙草之稻光,天空之刃","阿莫斯之弓,天空之傲,天空之卷","匣里龙吟,西风长枪,祭礼剑","西风剑,西风弓,匣里灭辰","黎明神剑,弹弓,讨龙英杰谭"}
    };
    SharedPreferences prefs;
    JSONObject state;
    int tab;
    LinearLayout root, body;
    Random rng=new Random();
    String lastResult="";
    int resultTab=-1;
    int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    public void onCreate(Bundle b){super.onCreate(b);
        if(Build.VERSION.SDK_INT>=31){
            ink=getColor(android.R.color.system_accent1_700);
            primaryContainer=getColor(android.R.color.system_accent1_100);
            surface=getColor(android.R.color.system_neutral1_100);
            bg=getColor(android.R.color.system_neutral1_10);
            muted=getColor(android.R.color.system_neutral1_700);
        }
        configureWindow();
        prefs=getSharedPreferences("wish",MODE_PRIVATE);
        try {state=new JSONObject(prefs.getString("state","{}"));} catch(Exception e){state=new JSONObject();}
        tab=prefs.getInt("tab",0); inventory(); save(); render();
    }
    JSONObject pool(int t){
        JSONObject p=state.optJSONObject("pool"+t);
        if(p==null){p=new JSONObject(); try{for(int i=0;i<5;i++)p.put(""+i,defaults[t][i]); state.put("pool"+t,p);}catch(Exception ignored){}}
        return p;
    }
    JSONObject stats(int t){
        JSONObject s=state.optJSONObject("stats"+t);
        if(s==null){s=new JSONObject();try{state.put("stats"+t,s);}catch(Exception ignored){}}
        return s;
    }
    void save(){prefs.edit().putString("state",state.toString()).putInt("tab",tab).apply();}
    void put(JSONObject o,String k,Object v){try{o.put(k,v);}catch(Exception e){throw new IllegalStateException(e);}}
    GradientDrawable shape(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
    LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
    TextView label(String s,int size,int color){TextView v=new TextView(this);v.setText(s);v.setTextSize(size);v.setTextColor(color);return v;}
    void pad(View v,int p){v.setPadding(dp(p),dp(p),dp(p),dp(p));}
    void gap(LinearLayout l,int h){l.addView(new View(this),-1,dp(h));}
    RippleDrawable ripple(int color,int radius){
        return new RippleDrawable(ColorStateList.valueOf(0x24354b68),shape(color,radius),null);
    }
    Button button(String s, Runnable action,boolean primary){
        Button b=new Button(this);b.setText(s);b.setAllCaps(false);
        b.setTextSize(14);b.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
        b.setTextColor(primary?white:ink);b.setBackgroundTintList(null);
        b.setStateListAnimator(null);b.setBackground(ripple(primary?ink:surface,28));
        b.setOnClickListener(v->action.run());return b;
    }
    void configureWindow(){
        Window w=getWindow();
        w.setStatusBarColor(Color.TRANSPARENT);w.setNavigationBarColor(Color.TRANSPARENT);
        if(Build.VERSION.SDK_INT>=29){w.setStatusBarContrastEnforced(false);w.setNavigationBarContrastEnforced(false);}
        if(Build.VERSION.SDK_INT>=28){
            WindowManager.LayoutParams a=w.getAttributes();
            a.layoutInDisplayCutoutMode=Build.VERSION.SDK_INT>=30
                ?WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
                :WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            w.setAttributes(a);
        }
        if(Build.VERSION.SDK_INT>=30) w.setDecorFitsSystemWindows(false);
        else w.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE
            |View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN|View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
        View decor=w.getDecorView();
        int flags=decor.getSystemUiVisibility()|View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
        if(Build.VERSION.SDK_INT>=26)flags|=View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        decor.setSystemUiVisibility(flags);
    }
    void safeInsets(View v){
        v.setOnApplyWindowInsetsListener((view,insets)->{
            if(Build.VERSION.SDK_INT>=30){
                android.graphics.Insets safe=insets.getInsets(WindowInsets.Type.systemBars()
                    |WindowInsets.Type.displayCutout()|WindowInsets.Type.ime());
                view.setPadding(safe.left,safe.top,safe.right,safe.bottom);
            }else{
                int left=insets.getSystemWindowInsetLeft(),top=insets.getSystemWindowInsetTop();
                int right=insets.getSystemWindowInsetRight(),bottom=insets.getSystemWindowInsetBottom();
                if(Build.VERSION.SDK_INT>=28 && insets.getDisplayCutout()!=null){
                    android.view.DisplayCutout c=insets.getDisplayCutout();
                    left=Math.max(left,c.getSafeInsetLeft());right=Math.max(right,c.getSafeInsetRight());
                    top=Math.max(top,c.getSafeInsetTop());bottom=Math.max(bottom,c.getSafeInsetBottom());
                }
                view.setPadding(left,top,right,bottom);
            }
            return insets;
        });
        v.requestApplyInsets();
    }
    class NavIcon extends View {
        final int kind; final boolean selected; final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
        NavIcon(int k,boolean active){super(MainActivity.this);kind=k;selected=active;}
        protected void onDraw(Canvas c){
            super.onDraw(c);float cx=getWidth()/2f,cy=getHeight()/2f,unit=getResources().getDisplayMetrics().density;
            if(selected){paint.setStyle(Paint.Style.FILL);paint.setColor(primaryContainer);
                c.drawRoundRect(cx-32*unit,cy-16*unit,cx+32*unit,cy+16*unit,16*unit,16*unit,paint);}
            c.save();c.translate(cx-12*unit,cy-12*unit);c.scale(unit,unit);
            paint.setColor(ink);paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(2);
            paint.setStrokeCap(Paint.Cap.ROUND);paint.setStrokeJoin(Paint.Join.ROUND);
            if(kind==0){
                c.drawCircle(12,7,4,paint);Path q=new Path();q.moveTo(4,21);q.lineTo(4,18);
                q.quadTo(12,11,20,18);q.lineTo(20,21);c.drawPath(q,paint);
            }else if(kind==1){
                Path q=new Path();q.moveTo(12,2);q.lineTo(15,9);q.lineTo(22,12);q.lineTo(15,15);
                q.lineTo(12,22);q.lineTo(9,15);q.lineTo(2,12);q.lineTo(9,9);q.close();c.drawPath(q,paint);
            }else if(kind==2){
                Path q=new Path();q.moveTo(8,16);q.lineTo(17,3);q.lineTo(21,2);q.lineTo(20,7);q.lineTo(11,19);
                c.drawPath(q,paint);c.drawLine(5,13,15,21,paint);c.drawLine(4,22,9,17,paint);
            }else{
                c.drawRoundRect(3,7,21,21,2,2,paint);
                c.drawRoundRect(2,3,22,8,2,2,paint);
                c.drawLine(9,12,15,12,paint);
            }
            c.restore();
        }
    }
    void navigation(){
        LinearLayout nav=new LinearLayout(this);nav.setGravity(Gravity.CENTER_VERTICAL);
        nav.setBackgroundColor(surface);nav.setPadding(dp(8),dp(4),dp(8),dp(4));
        nav.setMinimumHeight(dp(76));root.addView(nav,-1,-2);
        for(int i=0;i<4;i++){
            final int n=i;boolean active=i==tab;
            LinearLayout entry=column();entry.setGravity(Gravity.CENTER);entry.setBackground(ripple(surface,16));
            entry.setMinimumHeight(dp(68));entry.setSelected(active);entry.setContentDescription(titles[i]+(active?"，已选中":""));
            entry.addView(new NavIcon(i,active),-1,dp(36));
            TextView text=label(titles[i],12,ink);text.setGravity(Gravity.CENTER);
            if(active)text.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
            entry.addView(text);
            entry.setOnClickListener(v->{if(tab!=n){tab=n;save();render();}});
            nav.addView(entry,new LinearLayout.LayoutParams(0,-2,1));
        }
    }
    void render(){
        root=column();root.setBackgroundColor(bg);setContentView(root);safeInsets(root);
        LinearLayout header=column();header.setPadding(dp(20),dp(12),dp(20),dp(12));header.setBackgroundColor(bg);root.addView(header);
        TextView eyebrow=label("TEYVAT  /  WISH SIMULATOR",11,gold);header.addView(eyebrow);
        TextView title=label("祈愿观测台",28,ink);title.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));header.addView(title);
        ScrollView scroll=new ScrollView(this);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        body=column();pad(body,16);scroll.addView(body);
        if(tab==3){warehouse();navigation();return;}
        JSONObject s=stats(tab), p=pool(tab);
        LinearLayout card=column();pad(card,18);
        GradientDrawable gradient=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xff263950,0xff466276});gradient.setCornerRadius(dp(20));card.setBackground(gradient);body.addView(card);
        card.addView(label("祈愿卡池  /  "+titles[tab],14,0xffe7c58a));
        gap(card,8);
        String featured=tab==1?"常驻祈愿":p.optString("0").replace(",", " · ");
        TextView name=label(featured,24,white);name.setTypeface(null,Typeface.BOLD);card.addView(name);
        gap(card,12);
        int pity=s.optInt("p5"), four=s.optInt("p4"), limit=tab==2?80:90;
        card.addView(label("五星进度  "+pity+" / "+limit+"     四星进度  "+four+" / 10",14,white));
        ProgressBar bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);bar.setMax(limit);bar.setProgress(pity);bar.setProgressTintList(android.content.res.ColorStateList.valueOf(0xffe7c58a));card.addView(bar,-1,dp(12));
        card.addView(label("本池累计 "+s.optInt("total")+" 抽"+(tab!=1?"  ·  "+(s.optBoolean("guarantee")?"下次五星必定 UP":"未触发大保底"):"") ,14,0xffdce6f2));
        if(tab==0)card.addView(label("捕获明光 · 连续歪出 "+s.optInt("lossStreak")+"/3",14,0xffe7c58a));
        if(tab==2)card.addView(label("定轨："+s.optString("target",first(p.optString("0")))+"  ·  命定值 "+s.optInt("fate")+"/1",14,0xffe7c58a));
        gap(body,14);
        LinearLayout actions=new LinearLayout(this);body.addView(actions);
        actions.addView(button("祈愿一次",()->pull(1),true),new LinearLayout.LayoutParams(0,dp(52),1));
        actions.addView(button("祈愿十次",()->pull(10),true),new LinearLayout.LayoutParams(0,dp(52),1));
        gap(body,8);
        customControls();
        if(resultTab==tab && !lastResult.isEmpty()){
            gap(body,12);TextView result=label(lastResult,16,ink);pad(result,16);
            result.setBackground(shape(primaryContainer,20));body.addView(result);
        }
        gap(body,12);
        body.addView(button("编辑卡池内容",()->edit(),false),-1,dp(48));
        if(tab==2)body.addView(button("选择定轨武器",()->chooseTarget(),false),-1,dp(48));
        gap(body,16);
        LinearLayout history=column();pad(history,16);history.setBackground(shape(white,16));body.addView(history);
        TextView h=label("最近祈愿记录",20,ink);h.setTypeface(null,Typeface.BOLD);history.addView(h);
        JSONArray log=s.optJSONArray("log");
        if(log==null||log.length()==0)history.addView(label("暂无记录，开始一次祈愿吧。",14,muted));
        else for(int i=0;i<Math.min(30,log.length());i++){
            JSONObject item=log.optJSONObject(i);int r=item.optInt("r");
            TextView row=label("#"+item.optInt("n")+"   "+stars(r)+"  "+item.optString("name"),16,r==5?gold:r==4?0xff704caa:muted);
            row.setPadding(0,dp(7),0,dp(7));history.addView(row);
        }
        gap(body,12);body.addView(button("重置本池记录",()->new AlertDialog.Builder(this).setMessage("清除本池保底、定轨和历史记录？").setNegativeButton("取消",null).setPositiveButton("重置",(d,w)->{put(state,"stats"+tab,new JSONObject());save();render();}).show(),false));
        body.addView(button("规则与说明",()->rules(),false));
        navigation();
    }
    static ArrayList<String> split(String s){ArrayList<String>a=new ArrayList<>();for(String x:s.split("[,，、\\n]+"))if(!x.trim().isEmpty())a.add(x.trim());return a;}
    static String stars(int n){StringBuilder b=new StringBuilder();for(int i=0;i<n;i++)b.append("★");return b.toString();}
    static String first(String s){ArrayList<String>a=split(s);return a.isEmpty()?"":a.get(0);}
    String pick(String s){ArrayList<String>a=split(s);return a.get(rng.nextInt(a.size()));}
    String item(JSONObject p,int i){return p.optString(""+i);}
    double fiveRate(int count){
        int start=tab==2?63:74, hard=tab==2?80:90;
        if(count>=hard)return 1;
        return Math.min(1,(tab==2?.007:.006)+Math.max(0,count-start+1)*(tab==2?.07:.06));
    }
    JSONObject draw(){
        JSONObject s=stats(tab), p=pool(tab);
        int c5=s.optInt("p5")+1,c4=s.optInt("p4")+1;
        int r=rng.nextDouble()<fiveRate(c5)?5:0;
        if(r==0 && (c4>=10 || rng.nextDouble()<(tab==2?.06:tab==1?.051:.051)))r=4;
        if(r==0)r=3;
        String name;boolean usedRadiance=false;
        boolean g=s.optBoolean("guarantee");
        if(r==5){
            if(tab==1)name=pick(item(p,1));
            else if(tab==0){
                int losses=s.optInt("lossStreak");
                boolean radiance=!g && losses>=3;
                boolean up=g || radiance || rng.nextDouble()<.5;
                name=pick(item(p,up?0:1));put(s,"guarantee",!up);
                // Guaranteed wins leave the streak of 50/50 results unchanged.
                if(!g)put(s,"lossStreak",up?0:Math.min(3,losses+1));
                usedRadiance=radiance;
            }else{
                String target=s.optString("target",first(item(p,0)));
                boolean up=g||rng.nextDouble()<.75;
                int fate=s.optInt("fate");
                if(fate>=1){name=target;up=true;}
                else name=up?pick(item(p,0)):pick(item(p,1));
                put(s,"guarantee",!up);put(s,"fate",name.equals(target)?0:1);
            }
            put(s,"p5",0);
        }else{
            if(r==4){
                if(tab==1)name=pick(item(p,3));
                else{
                    boolean g4=s.optBoolean("g4");
                    boolean up=g4||rng.nextDouble()<(tab==2?.75:.5);
                    name=pick(item(p,up?2:3));put(s,"g4",!up);
                }
            }else name=pick(item(p,4));
            put(s,"p5",c5);
        }
        // A five-star also satisfies the four-star-or-higher guarantee.
        put(s,"p4",r>=4?0:c4);
        int n=s.optInt("total")+1;put(s,"total",n);
        JSONObject result=new JSONObject();put(result,"r",r);put(result,"name",name);put(result,"n",n);if(usedRadiance)put(result,"radiance",true);addInventory(name,r,1);
        JSONArray log=s.optJSONArray("log");if(log==null)log=new JSONArray();
        JSONArray next=new JSONArray();next.put(result);for(int i=0;i<Math.min(299,log.length());i++)next.put(log.opt(i));put(s,"log",next);
        return result;
    }
    JSONObject inventory(){
        JSONObject inv=state.optJSONObject("inventory");
        if(inv==null){
            inv=new JSONObject();put(state,"inventory",inv);
            for(int t=0;t<3;t++){
                JSONArray log=stats(t).optJSONArray("log");
                if(log!=null)for(int i=0;i<log.length();i++){
                    JSONObject x=log.optJSONObject(i);
                    if(x!=null)addInventory(x.optString("name"),x.optInt("r"),1);
                }
            }
        }
        return inv;
    }
    void addInventory(String name,int rarity,int count){
        JSONObject inv=state.optJSONObject("inventory");
        if(inv==null)inv=inventory();
        String key=rarity+":"+name;
        JSONObject entry=inv.optJSONObject(key);
        if(entry==null){entry=new JSONObject();put(entry,"name",name);put(entry,"r",rarity);put(entry,"count",0);put(inv,key,entry);}
        put(entry,"count",entry.optInt("count")+count);
    }
    void warehouse(){
        JSONObject inv=inventory();save();
        ArrayList<JSONObject> items=new ArrayList<>();
        Iterator<String> keys=inv.keys();int total=0;
        while(keys.hasNext()){
            JSONObject x=inv.optJSONObject(keys.next());
            if(x!=null){items.add(x);total+=x.optInt("count");}
        }
        Collections.sort(items,(a,b)->{
            int r=Integer.compare(b.optInt("r"),a.optInt("r"));
            return r!=0?r:a.optString("name").compareTo(b.optString("name"));
        });
        LinearLayout summary=column();pad(summary,18);summary.setBackground(shape(primaryContainer,24));body.addView(summary);
        summary.addView(label("祈愿仓库",24,ink));
        summary.addView(label("共 "+items.size()+" 种物品 · "+total+" 件",14,muted));
        gap(body,16);
        body.addView(button("重置仓库",()->resetWarehouse(),false),-1,dp(48));
        gap(body,12);
        if(items.isEmpty())body.addView(label("仓库为空，完成祈愿后物品会自动收录。",16,muted));
        for(JSONObject x:items){
            LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);pad(row,14);
            row.setBackground(shape(white,18));body.addView(row);
            int r=x.optInt("r");
            row.addView(label(stars(r)+"  "+x.optString("name"),16,r==5?gold:r==4?0xff704caa:muted),new LinearLayout.LayoutParams(0,-2,1));
            row.addView(label("×"+x.optInt("count"),16,ink));gap(body,8);
        }
    }
    void resetWarehouse(){
        new AlertDialog.Builder(this).setTitle("重置仓库")
            .setMessage("将永久清空全部收藏数量。卡池设置、祈愿记录和保底进度会保留。")
            .setNegativeButton("取消",null).setPositiveButton("清空仓库",(d,w)->{
                put(state,"inventory",new JSONObject());save();render();
            }).show();
    }
    void customControls(){
        LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);body.addView(row);
        EditText field=new EditText(this);
        field.setSingleLine(true);field.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        field.setTextSize(16);field.setHint("抽数");field.setContentDescription("自定义抽数，1 至 1000");
        field.setText(String.valueOf(prefs.getInt("customCount",20)));
        row.addView(field,new LinearLayout.LayoutParams(0,dp(52),1));
        Button action=button("祈愿 "+field.getText()+" 次",()->{
            int n;
            try{n=Integer.parseInt(field.getText().toString());}catch(NumberFormatException e){n=0;}
            if(n<1||n>1000){field.setError("请输入 1 至 1000");return;}
            android.view.inputmethod.InputMethodManager ime=(android.view.inputmethod.InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
            if(ime!=null)ime.hideSoftInputFromWindow(field.getWindowToken(),0);
            field.clearFocus();prefs.edit().putInt("customCount",n).apply();pull(n);
        },false);
        row.addView(action,new LinearLayout.LayoutParams(0,dp(48),2));
        field.addTextChangedListener(new android.text.TextWatcher(){
            public void beforeTextChanged(CharSequence s,int start,int count,int after){}
            public void onTextChanged(CharSequence s,int start,int before,int count){
                int n;
                try{n=Integer.parseInt(s.toString());}catch(NumberFormatException e){n=0;}
                boolean valid=n>=1 && n<=1000;
                action.setText(valid?"祈愿 "+n+" 次":"请输入 1 至 1000");
                action.setEnabled(valid);
                if(valid)prefs.edit().putInt("customCount",n).apply();
            }
            public void afterTextChanged(android.text.Editable e){}
        });
    }
    void pull(int count){
        inventory();
        StringBuilder out=new StringBuilder();int[] ranks=new int[6];
        for(int i=0;i<count;i++){
            JSONObject r=draw();int rank=r.optInt("r");ranks[rank]++;
            if(count<=10 || rank==5)out.append(stars(rank)).append("  ").append(r.optString("name"))
                .append(r.optBoolean("radiance")?" · 捕获明光":"").append("\n");
        }
        String summary=count>10?"五星 "+ranks[5]+" · 四星 "+ranks[4]+" · 三星 "+ranks[3]:"";
        lastResult="祈愿结果 · "+count+" 抽\n"+summary+(summary.isEmpty()?"":"\n")+out.toString().trim();
        resultTab=tab;save();render();
    }
    void edit(){
        JSONObject p=pool(tab);LinearLayout form=column();pad(form,16);EditText[] fields=new EditText[5];
        for(int i=0;i<5;i++){
            if(tab==1 && (i==0||i==2))continue;
            form.addView(label(labels[i]+(i==3&&tab==1?"（全部四星）":""),14,ink));
            EditText e=new EditText(this);e.setText(item(p,i));e.setTextSize(15);fields[i]=e;form.addView(e);
        }
        form.addView(label("多个名称用逗号分隔。池内同组等概率。",13,muted));
        ScrollView sc=new ScrollView(this);sc.addView(form);
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle("编辑 "+titles[tab]).setView(sc).setNegativeButton("取消",null).setPositiveButton("保存",null).create();
        dialog.setOnShowListener(d->dialog.getButton(-1).setOnClickListener(v->{
            String[] values=new String[5];
            for(int i=0;i<5;i++){
                values[i]=fields[i]==null?item(p,i):fields[i].getText().toString();
                if(fields[i]!=null && split(values[i]).isEmpty()){fields[i].setError("至少填写一个名称");return;}
                values[i]=String.join(",",new LinkedHashSet<>(split(values[i])));
            }
            if(tab==0 && split(values[0]).size()!=1){fields[0].setError("角色限定请填写一个五星 UP");return;}
            if(tab==2 && split(values[0]).size()!=2){fields[0].setError("武器限定请填写两把五星 UP");return;}
            boolean changed=!item(p,0).equals(values[0]);
            for(int i=0;i<5;i++)put(p,""+i,values[i]);
            if(tab==2 && changed){put(stats(tab),"fate",0);put(stats(tab),"target",first(values[0]));}
            save();dialog.dismiss();render();
        }));dialog.show();
        if(tab==2){
            // Target selection is separate from pool editing.
            Button neutral=dialog.getButton(-1);
        }
    }
    void chooseTarget(){
        ArrayList<String>a=split(item(pool(2),0));
        new AlertDialog.Builder(this).setTitle("选择定轨武器（更换会清零命定值）").setItems(a.toArray(new String[0]),(d,i)->{
            JSONObject s=stats(2);String current=s.optString("target",first(item(pool(2),0)));if(!a.get(i).equals(current)){put(s,"target",a.get(i));put(s,"fate",0);save();render();}
        }).show();
    }
    void rules(){
        String text="角色限定：五星基础 0.6%，最多 90 抽。非保底五星采用 50% UP 概率，歪后下次必出 UP。连续三次非保底判定歪出后，下一次非保底五星必出 UP，触发捕获明光。普通保底 UP 不清除连歪计数，非保底出 UP 后清零。四星基础 5.1%，最多 10 抽获得四星或以上，四星 UP 为 50%，歪后保底。\n\n常驻：五星 0.6%，最多 90 抽。四星 5.1%，最多 10 抽获得四星或以上。\n\n武器：五星 0.7%，最多 80 抽。五星 UP 75%，歪后保底 UP。定轨后获得非目标五星累积 1 点命定值，下次五星为目标。四星 6%，UP 75%。\n\n软保底采用社区常见近似曲线。捕获明光采用连续三次歪出后的确定触发模型。各池独立保存进度，模拟不消耗真实货币。";
        new AlertDialog.Builder(this).setTitle("规则与模拟说明").setMessage(text).setPositiveButton("关闭",null).show();
    }
}

