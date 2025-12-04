import requests, datetime
host='http://localhost:8080'
now=datetime.datetime.now()
future=now.replace(hour=14,minute=0,second=0,microsecond=0)
if future<=now:
    future=future+datetime.timedelta(days=1)
fstr=future.strftime('%Y-%m-%dT%H:%M:%S')
print('future',fstr)
seq=[]
seq.append(('POST','/api/customers',{'name':'Alice','email':'alice@example.com'}))
seq.append(('POST','/api/customers',{'name':'Bob','email':'bob@example.com'}))
seq.append(('POST','/api/restaurants',{'name':'Ocean View','address':'123 Beach Rd','phone':'+123456789','openTime':'12:00:00','closeTime':'22:00:00'}))
seq.append(('GET','/api/restaurants/1/availability?date='+now.strftime('%Y-%m-%d'),None))
seq.append(('GET','/api/restaurants/1/availability?date='+now.strftime('%Y-%m-%d')+'&time=14:00:00',None))
seq.append(('POST','/api/restaurants/1/tables',{'tableNumber':1,'capacity':4}))
seq.append(('POST','/api/restaurants/1/tables',{'tableNumber':2,'capacity':2}))
seq.append(('POST','/api/reservations',{'tableId':1,'customerId':1,'reservationTime':fstr,'guests':2}))
seq.append(('POST','/api/reservations',{'tableId':1,'customerId':1,'reservationTime':fstr,'guests':2}))
seq.append(('POST','/api/reservations',{'tableId':2,'customerId':1,'reservationTime':fstr,'guests':2}))
seq.append(('POST','/api/reservations',{'tableId':2,'customerId':1,'reservationTime':fstr,'guests':3}))
seq.append(('POST','/api/reservations/1/cancel',None))
seq.append(('POST','/api/reservations/1/confirm',None))
seq.append(('POST','/api/reservations/1/complete',None))
seq.append(('GET','/api/customers/1/reservations',None))
seq.append(('POST','/api/reservations',{'tableId':1,'customerId':1,'reservationTime':'2000-01-01T10:00:00','guests':2}))
seq.append(('POST','/api/reservations',{'tableId':1,'customerId':1,'reservationTime':now.strftime('%Y-%m-%dT')+'23:00:00','guests':2}))
seq.append(('POST','/api/reservations',{'tableId':1}))
seq.append(('POST','/api/reservations/1/cancel',None))
seq.append(('POST','/api/reservations/1/cancel',None))
seq.append(('GET','/api/reservations/99999',None))

out=[]
for i,(m,u,b) in enumerate(seq, start=1):
    try:
        url=host+u
        if m=='GET':
            r=requests.get(url,timeout=10)
        else:
            r=requests.post(url,json=b,timeout=10)
        out.append((i,r.status_code,r.text))
        print(i,r.status_code)
    except Exception as e:
        out.append((i,-1,str(e)))
        print(i,'ERR',e)

with open('validation-report.md','w',encoding='utf8') as f:
    f.write('# Validation Report\n\n')
    import time
    f.write('Executed on: '+time.strftime('%m/%d/%Y %H:%M:%S')+'\n\n')
    for i,s,t in out:
        f.write(f'[{i}] Status: {s}\n')
        f.write(t+'\n\n')
print('written')
