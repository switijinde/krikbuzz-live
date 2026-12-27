
import { useEffect, useState } from 'react'
import './App.css'

// API configuration for local and production deployment
const API = (import.meta.env.VITE_API_URL || 'http://localhost:8080').replace(/\/$/, '')
const WS = API.replace(/^http/, 'ws')

function App() {
  const [match, setMatch] = useState(null)
  const [score, setScore] = useState(null)
  const [balls, setBalls] = useState([])
  const [connection, setConnection] = useState('Connecting...')
  const [lastSeq, setLastSeq] = useState(0)

  const [aiCommentary, setAiCommentary] = useState('')
  const [commentaryLoading, setCommentaryLoading] = useState(false)

  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')

  const [user, setUser] = useState(() => {
    try {
      return JSON.parse(localStorage.getItem('krikbuzzUser')) || null
    } catch {
      return null
    }
  })

  const [authError, setAuthError] = useState('')
  const [authLoading, setAuthLoading] = useState(false)

  const [predictionOver, setPredictionOver] = useState('1')
  const [predictionInnings, setPredictionInnings] = useState('1')
  const [predictionBucket, setPredictionBucket] = useState('0-5')
  const [predictionMessage, setPredictionMessage] = useState('')
  const [leaderboard, setLeaderboard] = useState([])

  // FAN CHAT STATES
  const [chatMessages, setChatMessages] = useState([])
  const [chatText, setChatText] = useState('')
  const [chatMessage, setChatMessage] = useState('')
  const [chatLoading, setChatLoading] = useState(false)

  // ASK MATCH STATES
  const [question, setQuestion] = useState('')
  const [answer, setAnswer] = useState('')
  const [askLoading, setAskLoading] = useState(false)

  async function readResponse(response) {
    const text = await response.text()

    try {
      return JSON.parse(text)
    } catch {
      return text
    }
  }

  function getErrorMessage(data, fallback) {
    if (typeof data === 'string') return data
    return data?.error || data?.message || fallback
  }

  // LOGIN
  async function handleLogin(e) {
    e.preventDefault()
    setAuthError('')
    setAuthLoading(true)

    try {
      const response = await fetch(`${API}/api/auth/login`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ email, password })
      })

      const data = await readResponse(response)

      if (!response.ok) {
        throw new Error(getErrorMessage(data, 'Invalid email or password'))
      }

      localStorage.setItem('krikbuzzToken', data.token)
      localStorage.setItem('krikbuzzUser', JSON.stringify(data.user))

      setUser(data.user)
      setPassword('')
      setEmail('')
    } catch (error) {
      setAuthError(error.message || 'Login failed. Please try again.')
    } finally {
      setAuthLoading(false)
    }
  }

  // LOGOUT
  function handleLogout() {
    localStorage.removeItem('krikbuzzToken')
    localStorage.removeItem('krikbuzzUser')
    setUser(null)
    setChatMessage('')
  }

  // LEADERBOARD
  async function loadLeaderboard() {
    if (!match) return

    try {
      const response = await fetch(
        `${API}/api/matches/${match.id}/leaderboard`
      )

      if (!response.ok) throw new Error('Unable to load leaderboard')

      const data = await response.json()
      setLeaderboard(data)
    } catch (error) {
      console.error('Leaderboard error:', error)
    }
  }

  // SUBMIT PREDICTION
  async function submitPrediction(e) {
    e.preventDefault()
    setPredictionMessage('')

    const token = localStorage.getItem('krikbuzzToken')

    if (!token || !match) {
      setPredictionMessage('Please login first.')
      return
    }

    try {
      const response = await fetch(
        `${API}/api/matches/${match.id}/predictions`,
        {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
            Authorization: `Bearer ${token}`
          },
          body: JSON.stringify({
            innings: Number(predictionInnings),
            over: Number(predictionOver),
            bucket: predictionBucket
          })
        }
      )

      const data = await readResponse(response)

      if (!response.ok) {
        throw new Error(getErrorMessage(data, 'Prediction failed'))
      }

      setPredictionMessage('Prediction submitted successfully!')
      loadLeaderboard()
    } catch (error) {
      setPredictionMessage(error.message)
    }
  }

  // LOAD FAN CHAT HISTORY
  async function loadChat(matchId) {
    try {
      const response = await fetch(
        `${API}/api/matches/${matchId}/chat`
      )

      if (!response.ok) throw new Error('Unable to load chat')

      const data = await response.json()
      setChatMessages(Array.isArray(data) ? data : [])
    } catch (error) {
      console.error('Chat loading error:', error)
    }
  }

  // SEND FAN CHAT MESSAGE
  async function submitChat(e) {
    e.preventDefault()
    setChatMessage('')

    const token = localStorage.getItem('krikbuzzToken')

    if (!token) {
      setChatMessage('Please login to send a message.')
      return
    }

    if (!chatText.trim() || !match) {
      setChatMessage('Please enter a message.')
      return
    }

    setChatLoading(true)

    try {
      const response = await fetch(
        `${API}/api/matches/${match.id}/chat`,
        {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
            Authorization: `Bearer ${token}`
          },
          body: JSON.stringify({ text: chatText.trim() })
        }
      )

      const data = await readResponse(response)

      if (!response.ok) {
        throw new Error(getErrorMessage(data, 'Message could not be sent'))
      }

      setChatText('')
      setChatMessage('Message sent successfully!')
      await loadChat(match.id)
    } catch (error) {
      setChatMessage(error.message)
    } finally {
      setChatLoading(false)
    }
  }

  // ASK MATCH USING AI
  async function askMatch(e) {
    e.preventDefault()
    setAnswer('')

    const token = localStorage.getItem('krikbuzzToken')

    if (!token) {
      setAnswer('Please login first to ask a question.')
      return
    }

    if (!question.trim() || !match) {
      setAnswer('Please enter your question.')
      return
    }

    setAskLoading(true)

    try {
      const response = await fetch(
        `${API}/api/matches/${match.id}/ask`,
        {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
            Authorization: `Bearer ${token}`
          },
          body: JSON.stringify({ question: question.trim() })
        }
      )

      const data = await readResponse(response)

      if (!response.ok) {
        throw new Error(getErrorMessage(data, 'Unable to answer your question'))
      }

      setAnswer(data.answer || 'No answer received.')
    } catch (error) {
      setAnswer(error.message)
    } finally {
      setAskLoading(false)
    }
  }

  // LOAD MATCH AND CONNECT WEBSOCKET
  useEffect(() => {
    let socket
    let active = true

    async function loadAICommentary(matchId) {
      try {
        setCommentaryLoading(true)

        const response = await fetch(
          `${API}/api/matches/${matchId}/commentary`
        )

        if (!response.ok) throw new Error('Commentary request failed')

        const data = await response.json()

        if (active) {
          setAiCommentary(data.commentary || 'Waiting for commentary...')
        }
      } catch (error) {
        console.error('AI Commentary error:', error)
      } finally {
        if (active) setCommentaryLoading(false)
      }
    }

    async function loadMatch() {
      try {
        const matchResponse = await fetch(`${API}/api/matches`)

        if (!matchResponse.ok) {
          throw new Error('Unable to load matches')
        }

        const matches = await matchResponse.json()

        if (!Array.isArray(matches) || !matches.length || !active) return

        const currentMatch = matches[0]
        setMatch(currentMatch)

        const [scoreResponse, ballsResponse] = await Promise.all([
          fetch(`${API}/api/matches/${currentMatch.id}/scoreboard`),
          fetch(`${API}/api/matches/${currentMatch.id}/balls?since=0`)
        ])

        if (!scoreResponse.ok || !ballsResponse.ok) {
          throw new Error('Unable to load match data')
        }

        const scoreData = await scoreResponse.json()
        const ballsData = await ballsResponse.json()

        if (!active) return

        setScore(scoreData)

        setBalls(
          (ballsData.balls || [])
            .sort((a, b) => b.seq - a.seq)
            .slice(0, 12)
        )

        const latestSeq = Math.max(
          0,
          ...(ballsData.balls || []).map(ball => ball.seq)
        )

        setLastSeq(latestSeq)

        loadAICommentary(currentMatch.id)
        loadChat(currentMatch.id)

        // PRODUCTION WEBSOCKET CONNECTION
        socket = new WebSocket(
          `${WS}/ws?matchId=${currentMatch.id}&since=${latestSeq}`
        )

        socket.onopen = () => {
          if (active) setConnection('Connected')
        }

        socket.onclose = () => {
          if (active) setConnection('Disconnected')
        }

        socket.onerror = () => {
          if (active) setConnection('Connection error')
        }

        socket.onmessage = async (event) => {
          try {
            const message = JSON.parse(event.data)

            if (message.type !== 'ball') return

            const newBall = message.ball

            if (!active) return

            setBalls(previous =>
              [newBall, ...previous].slice(0, 12)
            )

            setLastSeq(newBall.seq)

            const updatedScore = await fetch(
              `${API}/api/matches/${currentMatch.id}/scoreboard`
            )

            if (updatedScore.ok && active) {
              setScore(await updatedScore.json())
              loadAICommentary(currentMatch.id)
            }
          } catch (error) {
            console.error('WebSocket message error:', error)
          }
        }
      } catch (error) {
        console.error('Unable to load match:', error)

        if (active) {
          setConnection('Backend unavailable')
        }
      }
    }

    loadMatch()

    return () => {
      active = false

      if (socket) {
        socket.close()
      }
    }
  }, [])

  return (
    <div className="app">

      <header className="topbar">
        <div className="brand">
          🏏 KRIKBUZZ <span>LIVE</span>
        </div>

        <div className="live-status">
          <span className="live-dot"></span> {connection}
        </div>
      </header>

      <main className="container">

        <div className="page-heading">
          <p>CRICKET • LIVE MATCH CENTRE</p>
          <h1>Match Dashboard</h1>
        </div>

        {/* LOGIN SECTION */}
        <section className="auth-section">
          {user ? (
            <div className="logged-in">
              <div>
                <strong>Welcome, {user.name}!</strong>
                <p>{user.email} • {user.role}</p>
              </div>

              <button className="logout-btn" onClick={handleLogout}>
                Logout
              </button>
            </div>
          ) : (
            <>
              <div className="auth-heading">
                <h2>Login to Krikbuzz</h2>
                <p>Login to participate in predictions and fan chat.</p>
              </div>

              <form onSubmit={handleLogin} className="login-form">
                <input
                  type="email"
                  placeholder="Enter your email"
                  value={email}
                  onChange={e => setEmail(e.target.value)}
                  required
                />

                <input
                  type="password"
                  placeholder="Enter your password"
                  value={password}
                  onChange={e => setPassword(e.target.value)}
                  required
                />

                <button type="submit" disabled={authLoading}>
                  {authLoading ? 'Logging in...' : 'Login'}
                </button>
              </form>

              {authError && <p className="auth-error">{authError}</p>}
            </>
          )}
        </section>

        {/* MATCH SCOREBOARD */}
        <section className="match-card">
          <div className="match-label">
            <span className="live-badge">● LIVE</span>
            <span>{match?.name || 'Loading match...'}</span>
          </div>

          <div className="teams">
            <div className="team">
              <div className="team-icon">🇮🇳</div>
              <h2>{match?.teamA || 'India'}</h2>
            </div>

            <div className="score">
              <h1>{score ? `${score.runs}/${score.wickets}` : '---/--'}</h1>
              <p>{score ? `${score.overs} Overs` : 'Loading...'}</p>
              <small>VS</small>
            </div>

            <div className="team">
              <div className="team-icon">🇦🇺</div>
              <h2>{match?.teamB || 'Australia'}</h2>
            </div>
          </div>

          <div className="score-footer">
            <div>
              <span>RUN RATE</span>
              <strong>{score?.runRate ?? '0.00'}</strong>
            </div>

            <div>
              <span>OVERS</span>
              <strong>{score?.overs ?? '0.0'}</strong>
            </div>

            <div>
              <span>WICKETS</span>
              <strong>{score?.wickets ?? 0}</strong>
            </div>
          </div>
        </section>

        {/* AI COMMENTARY */}
        <section className="ai-commentary-section">
          <div className="section-heading">
            <div>
              <p>POWERED BY GEMINI AI</p>
              <h2>🤖 AI Match Commentary</h2>
            </div>

            <span className="live-badge">● AI LIVE</span>
          </div>

          <div className="ai-commentary-card">
            {commentaryLoading && !aiCommentary
              ? <p>Generating AI commentary...</p>
              : <p>{aiCommentary || 'Waiting for AI commentary...'}</p>
            }
          </div>
        </section>

        {/* PREDICTIONS */}
        <section className="prediction-section">
          <div className="section-heading">
            <div>
              <p>MAKE YOUR CALL</p>
              <h2>🏏 Match Predictions</h2>
            </div>
          </div>

          {!user ? (
            <p className="empty">Please login to submit your prediction.</p>
          ) : (
            <form onSubmit={submitPrediction} className="prediction-form">
              <label>Innings</label>
              <select
                value={predictionInnings}
                onChange={e => setPredictionInnings(e.target.value)}
              >
                <option value="1">1st Innings</option>
                <option value="2">2nd Innings</option>
              </select>

              <label>Over Number</label>
              <select
                value={predictionOver}
                onChange={e => setPredictionOver(e.target.value)}
              >
                {Array.from({ length: 20 }, (_, i) => (
                  <option key={i + 1} value={i + 1}>
                    Over {i + 1}
                  </option>
                ))}
              </select>

              <label>Predict Total Runs</label>
              <select
                value={predictionBucket}
                onChange={e => setPredictionBucket(e.target.value)}
              >
                <option value="0-5">0 - 5 Runs</option>
                <option value="6-10">6 - 10 Runs</option>
                <option value="11+">11+ Runs</option>
              </select>

              <button type="submit">Submit Prediction</button>

              {predictionMessage && (
                <p className="prediction-message">{predictionMessage}</p>
              )}
            </form>
          )}

          <div className="leaderboard-heading">
            <h2>🏆 Leaderboard</h2>
            <button onClick={loadLeaderboard}>Refresh</button>
          </div>

          {leaderboard.length === 0 ? (
            <p className="empty">Click Refresh to load leaderboard.</p>
          ) : (
            <div className="leaderboard-list">
              {leaderboard.map((player, index) => (
                <div className="leaderboard-item" key={index}>
                  <strong>#{index + 1} {player.name}</strong>
                  <span>{player.points} Points</span>
                </div>
              ))}
            </div>
          )}
        </section>

        {/* FAN CHAT */}
        <section className="chat-section">
          <div className="section-heading">
            <div>
              <p>CONNECT WITH OTHER FANS</p>
              <h2>💬 Fan Chat</h2>
            </div>

            <span className="live-badge">● FAN ZONE</span>
          </div>

          <div className="chat-messages">
            {chatMessages.length === 0 ? (
              <p className="empty">No messages yet. Start the conversation!</p>
            ) : (
              chatMessages.map(message => (
                <div className="chat-message" key={message.id}>
                  <strong>{message.userName || 'Fan'}</strong>
                  <p>{message.text}</p>
                  <small>
                    {message.createdAt
                      ? new Date(message.createdAt).toLocaleString()
                      : ''}
                  </small>
                </div>
              ))
            )}
          </div>

          {user ? (
            <form onSubmit={submitChat} className="chat-form">
              <input
                type="text"
                placeholder="Share your match thoughts..."
                value={chatText}
                onChange={e => setChatText(e.target.value)}
                maxLength={500}
                required
              />

              <button type="submit" disabled={chatLoading}>
                {chatLoading ? 'Sending...' : 'Send'}
              </button>
            </form>
          ) : (
            <p className="empty">Please login to join the fan chat.</p>
          )}

          {chatMessage && (
            <p className="chat-feedback">{chatMessage}</p>
          )}

          <p className="chat-note">
            Messages are checked by AI moderation. Be respectful to other fans.
          </p>
        </section>

        {/* ASK THE MATCH */}
        <section className="ask-section">
          <div className="section-heading">
            <div>
              <p>POWERED BY GEMINI AI</p>
              <h2>🤖 Ask the Match</h2>
            </div>
          </div>

          <form onSubmit={askMatch} className="ask-form">
            <input
              type="text"
              placeholder="Example: Which teams are playing?"
              value={question}
              onChange={e => setQuestion(e.target.value)}
              required
            />

            <button type="submit" disabled={askLoading}>
              {askLoading ? 'Thinking...' : 'Ask AI'}
            </button>
          </form>

          {answer && (
            <div className="ask-answer">
              <strong>AI Answer</strong>
              <p>{answer}</p>
            </div>
          )}
        </section>

        {/* BALL BY BALL */}
        <section className="balls-section">
          <div className="section-heading">
            <div>
              <p>LIVE COMMENTARY</p>
              <h2>Ball by Ball</h2>
            </div>

            <span className="live-badge">● LIVE UPDATES</span>
          </div>

          {balls.length === 0 ? (
            <p className="empty">Waiting for ball updates...</p>
          ) : (
            <div className="ball-list">
              {balls.map(ball => (
                <div className="ball-item" key={ball.id}>
                  <div className="ball-number">
                    {ball.overNumber}.{ball.ballNumber}
                  </div>

                  <div className="ball-info">
                    <strong>{ball.commentary}</strong>
                    <p>{ball.batsman} • {ball.bowler}</p>
                  </div>

                  <div
                    className={`runs ${
                      ball.runs === 4 || ball.runs === 6 ? 'boundary' : ''
                    }`}
                  >
                    {ball.wickets > 0 ? 'W' : ball.runs}
                  </div>
                </div>
              ))}
            </div>
          )}
        </section>

      </main>

      <footer>
        © 2026 Krikbuzz Live • Real-time Cricket Experience
      </footer>
    </div>
  )
}

export default App
